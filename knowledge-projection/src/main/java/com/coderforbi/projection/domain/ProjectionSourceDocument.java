package com.coderforbi.projection.domain;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contrat d'entrée indépendant du module d'ingestion et des moteurs d'index.
 *
 * @param documentId identité documentaire gouvernée
 * @param versionId identité de version
 * @param project projet propriétaire
 * @param domain domaine métier ou technique
 * @param permissions permissions héritées du référentiel
 * @param title titre du document
 * @param sections unités structurelles projetables
 * @param metadata métadonnées de filtrage
 */
public record ProjectionSourceDocument(
        String documentId,
        String versionId,
        String project,
        String domain,
        Set<String> permissions,
        String title,
        List<ProjectionSourceSection> sections,
        Map<String, String> metadata
) {
    /** Valide et copie défensivement l'entrée de projection. */
    public ProjectionSourceDocument {
        requireText(documentId, "L'identifiant document est obligatoire");
        requireText(versionId, "L'identifiant de version est obligatoire");
        requireText(project, "Le projet est obligatoire");
        requireText(domain, "Le domaine est obligatoire");
        title = title == null ? "" : title;
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
        sections = sections == null ? List.of() : List.copyOf(sections);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
    }
}
