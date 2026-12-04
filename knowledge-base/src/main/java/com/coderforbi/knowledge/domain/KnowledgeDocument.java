package com.coderforbi.knowledge.domain;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Agrégat documentaire gouverné dont l'identité survit aux versions.
 */
public record KnowledgeDocument(
        String id,
        String title,
        KnowledgeSourceType sourceType,
        String sourceReference,
        String project,
        String domain,
        String owner,
        Set<String> permissions,
        List<KnowledgeDocumentVersion> versions,
        List<KnowledgeRelationship> relationships,
        Instant createdAt,
        Instant updatedAt
) {
    /** Valide et copie défensivement l'agrégat. */
    public KnowledgeDocument {
        requireText(id, "L'identifiant est obligatoire");
        requireText(title, "Le titre est obligatoire");
        requireText(sourceReference, "La référence source est obligatoire");
        requireText(project, "Le projet est obligatoire");
        requireText(domain, "Le domaine est obligatoire");
        requireText(owner, "Le propriétaire est obligatoire");
        if (sourceType == null || createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Le type source et les dates sont obligatoires");
        }
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
        versions = versions == null ? List.of() : List.copyOf(versions);
        relationships = relationships == null ? List.of() : List.copyOf(relationships);
        if (versions.isEmpty()) {
            throw new IllegalArgumentException("Un document doit posséder au moins une version");
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
