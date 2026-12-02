package com.kessler8.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Service
public class OllamaClientService {

    private final RestClient restClient;
    private final String defaultModel;

    public OllamaClientService(
            @Value("${kessler8.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${kessler8.ollama.model:llama3.2}") String defaultModel) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.defaultModel = defaultModel;
    }

    public String generate(String prompt) {
        try {
            Map<String, Object> body = Map.of(
                "model", defaultModel,
                "prompt", prompt,
                "stream", false
            );
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

            if (response != null && response.get("response") != null) {
                return response.get("response").toString();
            }
            return "[Ollama] Resposta vazia do modelo " + defaultModel;
        } catch (Exception ex) {
            return "[Ollama offline/fallback] Execução simulada local (" + defaultModel + "): " + prompt;
        }
    }
}
