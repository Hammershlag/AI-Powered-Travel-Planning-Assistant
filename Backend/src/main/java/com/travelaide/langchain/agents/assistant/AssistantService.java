package com.travelaide.langchain.agents.assistant;

import com.travelaide.user.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssistantService {
  private final AssistantAgent assistant;

  public AssistantAgentResponse chat(String conversationId, String prompt) {
    return assistant.process(conversationId, prompt);
  }
}
