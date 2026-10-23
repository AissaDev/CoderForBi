package com.devai.llm;

/**
 * Réponse brute normalisée d'un modèle de langage.
 *
 * @param content contenu textuel produit
 * @param model modèle ayant répondu
 */
public record LanguageModelResponse(String content, String model) {

    /**
     * Valide qu'une réponse exploitable a été produite.
     */
    public LanguageModelResponse {
        if (content == null || content.isBlank()) {
            throw new LanguageModelException("Le modèle a retourné une réponse vide");
        }
    }
}
