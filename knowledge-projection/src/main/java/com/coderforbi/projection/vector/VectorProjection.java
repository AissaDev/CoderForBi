package com.coderforbi.projection.vector;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Projection vectorielle d'une section gouvernée. */
public record VectorProjection(
        String projectionId,
        String documentId,
        String versionId,
        String sectionId,
        String project,
        String domain,
        Set<String> permissions,
        String modelId,
        List<Double> vector,
        String content,
        Map<String, String> metadata
) {
    /** Copie défensivement les données. */
    public VectorProjection {
        permissions = Set.copyOf(permissions);
        vector = List.copyOf(vector);
        metadata = Map.copyOf(metadata);
        if (vector.isEmpty()) throw new IllegalArgumentException("Le vecteur ne peut pas être vide");
    }
}
