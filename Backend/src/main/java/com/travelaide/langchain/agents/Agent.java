package com.travelaide.langchain.agents;

import com.travelaide.langchain.AgentTool;
import dev.langchain4j.model.chat.ChatModel;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

/**
 * Abstract base class for agents that process input text using a chat model and optional tools.
 */
@RequiredArgsConstructor
public abstract class Agent {

  protected final String systemMessage;

  protected final ChatModel chatModel;

  /** Tools available to the agent during processing. */
  protected List<AgentTool> tools;

  /** Tools that will provide an agent with additional context before processing. */
  protected List<AgentTool> preRequestTools;

  public abstract Object process(String conversationId, String inputText);

  public void registerTools(AgentTool... tools) {
    this.tools = Arrays.asList(tools);
  }

  public void registerPreRequestTools(AgentTool... knowledgeTools) {
    this.preRequestTools = Arrays.asList(knowledgeTools);
  }
}
