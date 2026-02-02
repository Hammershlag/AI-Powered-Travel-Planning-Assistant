package com.travelaide.langchain.agents.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class ConversationMemoryStore implements ChatMemoryStore {

  private final Map<Object, List<ChatMessage>> chatMemoryList = new ConcurrentHashMap<>();

  @Override
  public List<ChatMessage> getMessages(Object memoryId) {
    List<ChatMessage> chatMessages = chatMemoryList.getOrDefault(memoryId, List.of());
return chatMessages;
  }

  @Override
  public void updateMessages(Object memoryId, List<ChatMessage> messages) {
    chatMemoryList.put(memoryId, messages);
  }

  @Override
  public void deleteMessages(Object memoryId) {
    chatMemoryList.remove(memoryId);
  }
}
