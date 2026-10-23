package com.devai.llm.ollama;

import com.devai.llm.LanguageModelCapabilities;
import com.devai.llm.LanguageModelClient;
import com.devai.llm.LanguageModelException;
import com.devai.llm.LanguageModelRequest;
import com.devai.llm.LanguageModelResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Client HTTP direct de l'API locale Ollama.
 */
public final class OllamaLanguageModelClient implements LanguageModelClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final OllamaConfiguration configuration;

    /**
     * Construit le client direct Ollama.
     *
     * @param httpClient client HTTP Java
     * @param objectMapper sérialiseur JSON
     * @param configuration configuration locale
     */
    public OllamaLanguageModelClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            OllamaConfiguration configuration
    ) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.configuration = configuration;
    }

    /**
     * Construit un client avec les composants standards Java.
     *
     * @param configuration configuration Ollama
     */
    public OllamaLanguageModelClient(OllamaConfiguration configuration) {
        this(HttpClient.newHttpClient(), new ObjectMapper(), configuration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LanguageModelResponse generateDecision(LanguageModelRequest request) {
        OllamaChatRequestDTO payload = new OllamaChatRequestDTO(
                configuration.model(),
                List.of(
                        new OllamaChatRequestDTO.MessageDTO("system", request.systemPrompt()),
                        new OllamaChatRequestDTO.MessageDTO("user", request.userPrompt())
                ),
                false,
                "json"
        );

        HttpRequest httpRequest = HttpRequest.newBuilder(chatUri())
                .timeout(configuration.timeout())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(payload)))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    httpRequest,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new LanguageModelException(
                        "Ollama a répondu avec le statut HTTP " + response.statusCode()
                );
            }
            OllamaChatResponseDTO body = objectMapper.readValue(
                    response.body(),
                    OllamaChatResponseDTO.class
            );
            if (body.message() == null) {
                throw new LanguageModelException("La réponse Ollama ne contient aucun message");
            }
            return new LanguageModelResponse(body.message().content(), body.model());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new LanguageModelException("Appel Ollama interrompu", exception);
        } catch (IOException exception) {
            throw new LanguageModelException("Ollama est indisponible ou sa réponse est invalide", exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LanguageModelCapabilities capabilities() {
        return new LanguageModelCapabilities(
                "ollama",
                configuration.model(),
                true,
                true
        );
    }

    private URI chatUri() {
        return configuration.baseUri().resolve("/api/chat");
    }

    private String toJson(OllamaChatRequestDTO payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new LanguageModelException("Sérialisation de la requête Ollama impossible", exception);
        }
    }
}
