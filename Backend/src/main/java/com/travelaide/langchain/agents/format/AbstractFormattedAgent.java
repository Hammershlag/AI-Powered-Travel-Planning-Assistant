package com.travelaide.langchain.agents.format;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.langchain.AgentTool;
import com.travelaide.langchain.agents.Agent;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.*;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.CustomLog;
import lombok.SneakyThrows;
import org.springframework.core.GenericTypeResolver;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@CustomLog
public abstract class AbstractFormattedAgent<T> extends Agent {

  private final Class<T> typeParameterClass;

  private final ChatMemoryStore memoryStore;

  protected AbstractFormattedAgent(String systemMessage, ChatModel chatModel) {
    this(systemMessage, chatModel, null);
  }

  protected AbstractFormattedAgent(
      String systemMessage, ChatModel chatModel, ChatMemoryStore memoryStore) {
    super(systemMessage, chatModel);
    this.memoryStore = memoryStore;
    Type superClass = getClass().getGenericSuperclass();
    while (!(superClass instanceof ParameterizedType)
        || !((ParameterizedType) superClass).getRawType().equals(AbstractFormattedAgent.class)) {
      if (superClass instanceof ParameterizedType) {
        superClass =
            ((Class<?>) ((ParameterizedType) superClass).getRawType()).getGenericSuperclass();
      } else if (superClass instanceof Class) {
        superClass = ((Class<?>) superClass).getGenericSuperclass();
      } else {
        throw new IllegalStateException("Could not find AbstractFormattedAgent superclass");
      }
    }

    this.typeParameterClass =
        (Class<T>) ((ParameterizedType) superClass).getActualTypeArguments()[0];
  }

  @Override
  public T process(String conversationId, String inputText) {

    // Retrieve previous conversation history if memory store is available
    List<ChatMessage> history = new ArrayList<>();
    history.add(SystemMessage.from(this.systemMessage));

    // Retrieve previous conversation history if memory store is available
    if (memoryStore != null && conversationId != null) {
      List<ChatMessage> previousMessages = memoryStore.getMessages(conversationId);
      // Add previous messages (excluding system messages to avoid duplication)
      history.addAll(
          previousMessages.stream().filter(msg -> !(msg instanceof SystemMessage)).toList());
    }

    // Execute pre-request tools and include their context
    String knowledgeContext = executePreRequestTools(conversationId, inputText);
    if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
      history.add(SystemMessage.from("CONTEXT INFORMATION:\n\n" + knowledgeContext));
    }

    // Add the user message
    history.add(UserMessage.from(inputText));

    // Build ChatRequest with full history
    ResponseFormat responseFormat =
        ResponseFormat.builder()
            .type(ResponseFormatType.JSON)
            .jsonSchema(buildSchemaFromType())
            .build();

    List<ToolSpecification> toolSpecifications =
        tools != null ? tools.stream().map(AgentTool::toSpecification).toList() : List.of();

    ChatRequest request =
        ChatRequest.builder()
            .messages(history)
            .responseFormat(responseFormat)
            .toolSpecifications(toolSpecifications)
            .build();

    // Execute the chat model + tool loop
    AiMessage aiMessage = runWithToolLoop(request, toolSpecifications, conversationId);

    // Create a clean AI message without tool execution requests for memory storage
    AiMessage cleanAiMessage = AiMessage.from(aiMessage.text());

    history.add(cleanAiMessage);

    // Persist updated history - only user messages and final AI responses
    if (memoryStore != null && conversationId != null) {
      memoryStore.updateMessages(conversationId, history);
    }

    return parseResponse(aiMessage.text());
  }

  /** Execute all knowledge tools before the main request. */
  private String executePreRequestTools(String conversationId, String inputText) {
    if (preRequestTools == null || preRequestTools.isEmpty()) {
      return null;
    }

    log.info("Executing {} pre request tools", preRequestTools.size());

    StringBuilder contextBuilder = new StringBuilder();
    ObjectMapper objectMapper = new ObjectMapper();

    for (AgentTool<?, ?> tool : preRequestTools) {
      try {
        log.debug("Executing knowledge tool: {}", tool.toSpecification().name());

        Class<?>[] typeArgs =
            GenericTypeResolver.resolveTypeArguments(tool.getClass(), AgentTool.class);
        Class<?> argType = typeArgs != null ? typeArgs[1] : Object.class;

        // Convert inputText into the required argument type
        Object typedArg;
        if (String.class.equals(argType)) {
          typedArg = inputText;
        } else {
          typedArg = objectMapper.readValue(objectMapper.writeValueAsString(inputText), argType);
        }

        // Execute the tool
        @SuppressWarnings("unchecked")
        Object result = ((AgentTool<Object, Object>) tool).execute(typedArg, conversationId);

        // Append to context if not null
        if (result != null) {
          contextBuilder
              .append("### ")
              .append(tool.toSpecification().name())
              .append(" ###\n")
              .append(result)
              .append("\n\n");
        }

      } catch (Exception e) {
        log.error("Error executing knowledge tool: {}", tool.toSpecification().name(), e);
      }
    }

    return contextBuilder.toString();
  }

  /** Build initial messages including knowledge context if available */
  private List<ChatMessage> buildInitialMessages(String inputText, String knowledgeContext) {
    List<ChatMessage> messages = new ArrayList<>();

    messages.add(SystemMessage.from(systemMessage));

    if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
      String contextMessage = "CONTEXT INFORMATION:\n\n" + knowledgeContext;
      messages.add(SystemMessage.from(contextMessage));
    }

    messages.add(UserMessage.from(inputText));

    return messages;
  }

  @SneakyThrows
  private AiMessage runWithToolLoop(
      ChatRequest initialRequest,
      List<ToolSpecification> toolSpecifications,
      String conversationId) {

    log.info("Executing chat model with tool loop");
    List<ChatMessage> messages = new ArrayList<>(initialRequest.messages());
    boolean allowTools = true;

    while (true) {

      ChatRequest.Builder reqBuilder =
          ChatRequest.builder().responseFormat(initialRequest.responseFormat()).messages(messages);

      if (allowTools) {
        reqBuilder.toolSpecifications(toolSpecifications);
      }

      ChatResponse response = chatModel.chat(reqBuilder.build());
      AiMessage ai = response.aiMessage();

      if (!ai.hasToolExecutionRequests()) {
        log.info("No tool execution requests found");
        return ai;
      }

      List<ToolExecutionResultMessage> toolResults = new ArrayList<>();

      for (ToolExecutionRequest req : ai.toolExecutionRequests()) {
        log.debug("Executing tool: {}", req.name());
        // Find the matching tool
        AgentTool<?, ?> tool =
            tools.stream()
                .filter(t -> t.toSpecification().name().equals(req.name()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Unknown tool: " + req.name()));

        // Determine the argument type (A) using GenericTypeResolver
        Class<?>[] typeArgs =
            GenericTypeResolver.resolveTypeArguments(tool.getClass(), AgentTool.class);
        Class<?> argType = typeArgs != null ? typeArgs[1] : Object.class;

        // Deserialize JSON arguments into the correct type
        Object args = new ObjectMapper().readValue(req.arguments(), argType);

        // Execute the tool
        var result = ((AgentTool<Object, Object>) tool).execute(args, conversationId);

        // Add the result to the chat tool results
        String resultText = (result == null) ? "Tool executed successfully" : result.toString();
        toolResults.add(ToolExecutionResultMessage.from(req, resultText));
      }

      messages.add(ai);
      messages.addAll(toolResults);

      allowTools = false;
    }
  }

  private JsonSchema buildSchemaFromType() {
    return JsonSchemaUtils.buildSchemaFromClass(typeParameterClass);
  }

  private T parseResponse(String json) {
    return JsonSchemaUtils.fromJson(json, typeParameterClass);
  }
}
