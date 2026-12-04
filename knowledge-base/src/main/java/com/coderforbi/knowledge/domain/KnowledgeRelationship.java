package com.coderforbi.knowledge.domain;

import java.time.Instant;

/**
 * Relation explicite entre deux documents de connaissance.
 *
 * @param id identité de la relation
 * @param sourceDocumentId document source
 * @param targetDocumentId document cible
 * @param type type de relation
 * @param description justification lisible
 * @param createdAt date de création
 */
public record KnowledgeRelationship(
        String id,
        String sourceDocumentId,
        String targetDocumentId,
        KnowledgeRelationshipType type,
        String description,
        Instant createdAt
) {
    /** Valide la relation et interdit l'auto-référence. */
    public KnowledgeRelationship {
        requireText(id, "L'identifiant de relation est obligatoire");
        requireText(sourceDocumentId, "Le document source est obligatoire");
        requireText(targetDocumentId, "Le document cible est obligatoire");
        if (type == null || createdAt == null) {
            throw new IllegalArgumentException("Le type et la date de relation sont obligatoires");
        }
        if (sourceDocumentId.equals(targetDocumentId)) {
            throw new IllegalArgumentException("Un document ne peut pas être relié à lui-même");
        }
        description = description == null ? "" : description;
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
