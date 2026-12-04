package com.coderforbi.ingestion.domain;

import java.util.List;
import java.util.Map;

/**
 * Résultat normalisé du parsing structurel.
 *
 * @param sourceId identité source
 * @param format format d'origine
 * @param title titre extrait
 * @param language langage ou type de contenu
 * @param rawContent contenu source conservé
 * @param sections structures extraites
 * @param metadata métadonnées documentaires
 */
public record ParsedDocument(
        String sourceId,
        SourceFormat format,
        String title,
        String language,
        String rawContent,
        List<ParsedSection> sections,
        Map<String, String> metadata
) {
    /** Valide et copie défensivement le document analysé. */
    public ParsedDocument {
        if (sourceId == null || sourceId.isBlank() || format == null) {
            throw new IllegalArgumentException("L'identité source et le format sont obligatoires");
        }
        title = title == null ? "" : title;
        language = language == null ? "" : language;
        rawContent = rawContent == null ? "" : rawContent;
        sections = sections == null ? List.of() : List.copyOf(sections);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
