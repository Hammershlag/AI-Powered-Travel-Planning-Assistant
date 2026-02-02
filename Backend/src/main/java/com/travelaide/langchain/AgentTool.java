package com.travelaide.langchain;

import dev.langchain4j.agent.tool.ToolSpecification;

public interface AgentTool<R, A> {
  ToolSpecification toSpecification();

  /*
   * Executes the tool with the given arguments and conversation ID.
   * Conversation ID SHOULD not be added to the tool specification
   */
  R execute(A args, String conversationId);
}
