package com.travelaide.config.langchain;

import dev.langchain4j.http.client.jdk.JdkHttpClient;
import dev.langchain4j.http.client.jdk.JdkHttpClientBuilder;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.http.HttpClient;

import static dev.langchain4j.model.chat.Capability.RESPONSE_FORMAT_JSON_SCHEMA;

@Component
@Profile("lm-studio")
public class OpenAiLocalModelFactory extends OpenAiModelFactory {

  public OpenAiLocalModelFactory(OpenAiModelsProperties props) {
    super(props);
  }

  @Override
  public OpenAiChatModel getModel(String key) {
    OpenAiModelsProperties.ModelConfig config = props.getDefinitions().get(key);
    if (config == null) {
      throw new IllegalArgumentException("No local model configuration found for key: " + key);
    }

    HttpClient.Builder httpClientBuilder =
        HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1);

    JdkHttpClientBuilder jdkHttpClientBuilder =
        JdkHttpClient.builder().httpClientBuilder(httpClientBuilder);

    return OpenAiChatModel.builder()
        .apiKey(props.getApiKey())
        .baseUrl(props.getBaseUrl())
        .modelName(config.getModelName())
        .temperature(config.getTemperature())
        .supportedCapabilities(RESPONSE_FORMAT_JSON_SCHEMA)
        .strictJsonSchema(true)
        .httpClientBuilder(jdkHttpClientBuilder)
        .build();
  }
}
