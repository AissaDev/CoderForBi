package com.devai.llm;

/**
 * Capacités déclarées d'un fournisseur de modèle de langage.
 *
 * @param provider nom du fournisseur
 * @param model nom du modèle
 * @param structuredOutput indique si une sortie JSON structurée est demandée
 * @param local indique si le fournisseur est exécuté localement
 */
public record LanguageModelCapabilities(
        String provider,
        String model,
        boolean structuredOutput,
        boolean local
) {
}
