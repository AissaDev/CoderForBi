package com.coderforbi.projection.domain;

import java.util.Map;

/** Unité structurelle destinée aux projections de recherche. */
public record ProjectionSourceSection(
        String sectionId,
        String type,
        String title,
        String logicalPath,
        String content,
        int order,
        Map<String, String> metadata
) {
    /** Valide la section et copie ses métadonnées. */
    public ProjectionSourceSection {
        if (sectionId == null || sectionId.isBlank() || type == null || type.isBlank()) {
            throw new IllegalArgumentException("L'identité et le type de section sont obligatoires");
        }
        title = title == null ? "" : title;
        logicalPath = logicalPath == null ? "" : logicalPath;
        content = content == null ? "" : content;
        if (order < 0) throw new IllegalArgumentException("L'ordre ne peut pas être négatif");
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
