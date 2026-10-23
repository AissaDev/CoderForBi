package com.devai.llm.ollama;

/**
 * Portion utile de la réponse de l'API de conversation Ollama.
 *
 * @param model modèle ayant répondu
 * @param message message final
 */
public record OllamaChatResponseDTO(String model, MessageDTO message) {
    /** Message retourné par Ollama. */
    public record MessageDTO(String role, String content) {
    }
}
