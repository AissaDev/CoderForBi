package com.coderforbi.ingestion.domain;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

/**
 * Source brute présentée au pipeline d'ingestion.
 *
 * @param sourceId identité stable de la source
 * @param path chemin logique ou physique
 * @param format format détecté
 * @param content contenu source original
 * @param collectedAt date de collecte
 * @param metadata métadonnées du connecteur
 */
public record IngestionSource(
        String sourceId,
        Path path,
        SourceFormat format,
        String content,
        Instant collectedAt,
        Map<String, String> metadata
) {
    /** Valide et copie défensivement la source. */
    public IngestionSource {
        requireText(sourceId, "L'identifiant source est obligatoire");
        requireText(content, "Le contenu source est obligatoire");
        if (path == null || format == null || collectedAt == null) {
            throw new IllegalArgumentException("Le chemin, le format et la date sont obligatoires");
        }
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    /** Crée une source avec détection automatique du format. */
    public static IngestionSource detected(
            String sourceId,
            Path path,
            String content,
            Instant collectedAt,
            Map<String, String> metadata
    ) {
        return new IngestionSource(
                sourceId,
                path,
                SourceFormat.detect(path),
                content,
                collectedAt,
                metadata
        );
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
