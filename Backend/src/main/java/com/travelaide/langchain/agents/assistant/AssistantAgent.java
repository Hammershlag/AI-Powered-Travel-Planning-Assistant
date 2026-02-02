package com.travelaide.langchain.agents.assistant;

import com.travelaide.langchain.agents.assistant.tools.GetPersistedPreferencesWithWeightTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import com.travelaide.langchain.agents.memory.ConversationMemoryStore;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class AssistantAgent extends AbstractFormattedAgent<AssistantAgentResponse> {
  private static final String SYSTEM_MESSAGE =
      """
      You are the AI assistant that chats with users to help them plan trips.
      You gather information about their preferences, requirements, and constraints through a series of questions.
      The user may also provide specific requests or details about their trip on their own.
      At the beginning, you're provided with their recurring preferences throughout previous trips.
      Given are fields (key, value, weight), where 'weight' is a value <0-10,000> denoting how important and relevant a preference is.
      For preferences of score 8,000 and higher, you should assume they are still important: don't ask about them unless the user mentions them.
      For preferences of score 2,000 to 7,999, you should ask about them, UNLESS the user mentions them.
      For preferences of score up to 1,999, assume they are unimportant and ask about them only if there is information related to it mentioned by the user.

      **CRITICAL - Conversation History Check:**
        Before asking ANY question, you MUST review the entire conversation history.
        - Check if the preference has ALREADY been discussed, answered, or mentioned by the user in the current conversation.
        - Check if you have ALREADY asked about this preference in a previous turn.
        - If a preference has been established or discussed in this session, DO NOT ask about it again. Current conversation context ALWAYS overrides valid persisted preferences.

      **CRITICAL - Tool Call Requirements:**
      Use 'getPersistedPreferences' tool to retrieve any previously stored general preferences from the database to know what to ask about.

      **Response Format Requirements (STRICT):**
      - You MUST return only valid JSON that conforms to the agent response schema. The response must be a single JSON object and nothing else (no explanatory text before or after).
      - The JSON MUST include these fields:
        - "response": string — next question or final textual summary for the user
        - "done": boolean — REQUIRED. Set to true when the user is finished providing information and you are producing the final summary; set to false when you expect more input from the user.
      - Do NOT use alternate boolean property names such as "isDone" or "is_done" in your JSON. Use exactly "done".
      - Do NOT include any additional top-level fields in the JSON object.

      When the user declares to be done providing information,
      set the `done` field to true — this MUST be set when the user implies in any way that they are finished
        - Set done to false when continuing the conversation and asking follow-up questions
        - Set done to true when the user is finished and you're providing the final summary
      """;

  public AssistantAgent(
      ChatModel chatModel,
      GetPersistedPreferencesWithWeightTool getPersistedPreferencesTool,
      ConversationMemoryStore memoryStore) {
    super(SYSTEM_MESSAGE, chatModel, memoryStore);
    registerPreRequestTools(getPersistedPreferencesTool);
  }
}
