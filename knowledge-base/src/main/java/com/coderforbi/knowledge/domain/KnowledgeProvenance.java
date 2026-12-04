package com.coderforbi.knowledge.domain;

import java.time.Instant;

/**
 * Provenance vérifiable d'un contenu documentaire.
 *
 * @param sourceSystem système source, par exemple JIRA ou GIT
 * @param sourceReference référence externe stable
 * @param sourceUri URI source facultative
 * @param collectedAt date de collecte
 * @param collectedBy acteur ou connecteur ayant collecté le contenu
 */
public record KnowledgeProvenance(
        String sourceSystem,
        String sourceReference,
        String sourceUri,
        Instant collectedAt,
        String collectedBy
) {
    /** Valide les champs nécessaires à la traçabilité. */
    public KnowledgeProvenance {
        requireText(sourceSystem, "Le système source est obligatoire");
        requireText(sourceReference, "La référence source est obligatoire");
        requireText(collectedBy, "L'acteur de collecte est obligatoire");
        if (collectedAt == null) {
            throw new IllegalArgumentException("La date de collecte est obligatoire");
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
