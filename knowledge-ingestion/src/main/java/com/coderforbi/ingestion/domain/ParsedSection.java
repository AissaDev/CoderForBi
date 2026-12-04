package com.coderforbi.ingestion.domain;

import java.util.List;
import java.util.Map;

/**
 * Unité structurelle extraite d'une source.
 *
 * @param id identité stable dans le document
 * @param type type de structure, par exemple MARKDOWN_SECTION ou JAVA_METHOD
 * @param title titre ou signature
 * @param logicalPath chemin hiérarchique
 * @param order ordre d'apparition
 * @param startLine première ligne inclusive
 * @param endLine dernière ligne inclusive
 * @param content contenu exact de la section
 * @param metadata métadonnées structurelles
 * @param children sous-sections
 */
public record ParsedSection(
        String id,
        String type,
        String title,
        String logicalPath,
        int order,
        int startLine,
        int endLine,
        String content,
        Map<String, String> metadata,
        List<ParsedSection> children
) {
    /** Valide et copie défensivement la section. */
    public ParsedSection {
        requireText(id, "L'identifiant de section est obligatoire");
        requireText(type, "Le type de section est obligatoire");
        title = title == null ? "" : title;
        logicalPath = logicalPath == null ? "" : logicalPath;
        content = content == null ? "" : content;
        if (order < 0 || startLine < 1 || endLine < startLine) {
            throw new IllegalArgumentException("Ordre ou intervalle de lignes invalide");
        }
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
        children = children == null ? List.of() : List.copyOf(children);
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
