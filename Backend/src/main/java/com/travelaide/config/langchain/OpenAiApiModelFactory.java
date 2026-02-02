package com.travelaide.config.langchain;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import static dev.langchain4j.model.chat.Capability.RESPONSE_FORMAT_JSON_SCHEMA;

@Component
@Profile("openai-api")
public class OpenAiApiModelFactory extends OpenAiModelFactory {

  public OpenAiApiModelFactory(OpenAiModelsProperties props) {
    super(props);
  }

  @Override
  public OpenAiChatModel getModel(String key) {
    OpenAiModelsProperties.ModelConfig config = props.getDefinitions().get(key);
    if (config == null) {
      throw new IllegalArgumentException("No API model configuration found for key: " + key);
    }

    var builder =
        OpenAiChatModel.builder()
            .apiKey(props.getApiKey())
            .baseUrl(props.getBaseUrl())
            .modelName(config.getModelName())
            .temperature(config.getTemperature())
            .supportedCapabilities(RESPONSE_FORMAT_JSON_SCHEMA)
            .strictJsonSchema(true)
            .logRequests(config.isLogRequests())
            .logResponses(config.isLogResponses());
    if (config.getTimeout() != null) {
      builder.timeout(config.getTimeout());
    }

    return builder.build();
  }
}
