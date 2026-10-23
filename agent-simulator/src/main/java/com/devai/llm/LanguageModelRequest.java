package com.devai.llm;

/**
 * Requête indépendante du fournisseur envoyée au modèle.
 *
 * @param systemPrompt règles stables du planificateur
 * @param userPrompt contexte courant de la tâche
 */
public record LanguageModelRequest(String systemPrompt, String userPrompt) {

    /**
     * Valide le contenu minimal de la requête.
     */
    public LanguageModelRequest {
        if (systemPrompt == null || systemPrompt.isBlank()) {
            throw new IllegalArgumentException("Le prompt système est obligatoire");
        }
        if (userPrompt == null || userPrompt.isBlank()) {
            throw new IllegalArgumentException("Le contexte utilisateur est obligatoire");
        }
    }
}
