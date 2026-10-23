package com.devai.llm;

/**
 * Port indépendant du fournisseur pour appeler un modèle de langage.
 */
public interface LanguageModelClient {

    /**
     * Génère une réponse structurée à partir du contexte agentique.
     *
     * @param request requête normalisée
     * @return réponse brute du modèle
     */
    LanguageModelResponse generateDecision(LanguageModelRequest request);

    /**
     * Retourne les capacités configurées du fournisseur.
     *
     * @return capacités du client
     */
    LanguageModelCapabilities capabilities();
}
