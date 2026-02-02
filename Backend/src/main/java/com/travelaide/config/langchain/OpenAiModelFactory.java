package com.travelaide.config.langchain;

import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class OpenAiModelFactory {

  protected final OpenAiModelsProperties props;

  public abstract OpenAiChatModel getModel(String key);
}
