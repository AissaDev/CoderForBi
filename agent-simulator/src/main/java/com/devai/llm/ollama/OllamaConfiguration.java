package com.devai.llm.ollama;

import java.net.URI;
import java.time.Duration;

/**
 * Configuration immutable du client HTTP Ollama.
 *
 * @param baseUri adresse de base d'Ollama
 * @param model modèle local à appeler
 * @param timeout délai maximal de l'appel HTTP
 */
public record OllamaConfiguration(
        URI baseUri,
        String model,
        Duration timeout
) {

    /**
     * Valide les paramètres requis.
     */
    public OllamaConfiguration {
        if (baseUri == null) {
            throw new IllegalArgumentException("L'adresse Ollama est obligatoire");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Le modèle Ollama est obligatoire");
        }
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Le délai Ollama doit être positif");
        }
    }

    /**
     * Retourne une configuration locale adaptée au développement.
     *
     * @param model modèle local
     * @return configuration pointant vers localhost
     */
    public static OllamaConfiguration local(String model) {
        return new OllamaConfiguration(
                URI.create("http://localhost:11434"),
                model,
                Duration.ofSeconds(60)
        );
    }
}
