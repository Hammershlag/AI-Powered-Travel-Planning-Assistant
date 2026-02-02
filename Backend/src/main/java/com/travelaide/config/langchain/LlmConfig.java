package com.travelaide.config.langchain;

import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class LlmConfig{

  private final OpenAiModelFactory modelFactory;

  @Value("${langchain.models.default}")
  private String defaultModel;

  @Bean
  public OpenAiChatModel openAiChatModel() {
    return modelFactory.getModel(defaultModel);
  }
}
