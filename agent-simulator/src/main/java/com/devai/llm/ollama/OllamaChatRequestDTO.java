package com.devai.llm.ollama;

import java.util.List;

/**
 * Requête compatible avec l'API de conversation Ollama.
 *
 * @param model modèle demandé
 * @param messages messages système et utilisateur
 * @param stream désactive le streaming pour obtenir une réponse atomique
 * @param format format de sortie demandé
 */
public record OllamaChatRequestDTO(
        String model,
        List<MessageDTO> messages,
        boolean stream,
        String format
) {
    /** Message envoyé à Ollama. */
    public record MessageDTO(String role, String content) {
    }
}
