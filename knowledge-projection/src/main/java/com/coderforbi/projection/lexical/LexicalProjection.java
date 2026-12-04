package com.coderforbi.projection.lexical;

import java.util.Map;
import java.util.Set;

/** Document lexical reconstruit depuis une section gouvernée. */
public record LexicalProjection(
        String projectionId,
        String documentId,
        String versionId,
        String sectionId,
        String project,
        String domain,
        Set<String> permissions,
        String title,
        String logicalPath,
        String content,
        String normalizedContent,
        Map<String, Integer> termFrequencies,
        Map<String, String> metadata
) {
    /** Copie défensivement les collections. */
    public LexicalProjection {
        permissions = Set.copyOf(permissions);
        termFrequencies = Map.copyOf(termFrequencies);
        metadata = Map.copyOf(metadata);
    }
}
