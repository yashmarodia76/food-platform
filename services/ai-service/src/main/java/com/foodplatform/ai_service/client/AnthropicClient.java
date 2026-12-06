package com.foodplatform.ai_service.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

@Component
public class AnthropicClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;
    private final int maxTokens;

    public AnthropicClient(@Value("${anthropic.base-url}") String baseUrl,
                           @Value("${anthropic.api-key:}") String apiKey,
                           @Value("${anthropic.model}") String model,
                           @Value("${anthropic.max-tokens}") int maxTokens) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.apiKey = apiKey;
        this.model = model;
        this.maxTokens = maxTokens;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String complete(String system, String userText) {
        Request request = new Request(model, maxTokens, system,
                List.of(new Message("user", userText)));

        Response response = restClient.post()
                .uri("/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(Response.class);

        if (response == null || response.content() == null) {
            throw new IllegalStateException("Empty response from LLM");
        }
        return response.content().stream()
                .filter(c -> "text".equals(c.type()))
                .map(Content::text)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No text in LLM response"));
    }

    public record Message(String role, String content) {
    }

    public record Request(String model, @JsonProperty("max_tokens") int maxTokens,
                          String system, List<Message> messages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<Content> content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(String type, String text) {
    }
}