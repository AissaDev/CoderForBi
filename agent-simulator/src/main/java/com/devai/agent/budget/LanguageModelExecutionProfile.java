package com.devai.agent.budget;

/**
 * Profils de budget appliqués selon le type de fournisseur LLM.
 */
public enum LanguageModelExecutionProfile {
    /** Modèle local sans limite financière et avec limites d'appels détendues. */
    LOCAL_RELAXED,
    /** Fournisseur externe soumis à des quotas et limites strictes. */
    EXTERNAL_STRICT,
    /** Politique construite explicitement pour un environnement donné. */
    CUSTOM
}
