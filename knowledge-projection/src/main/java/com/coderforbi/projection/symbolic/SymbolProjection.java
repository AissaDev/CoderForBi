package com.coderforbi.projection.symbolic;

import java.util.Map;
import java.util.Set;

/** Symbole recherchable extrait d'un document structuré. */
public record SymbolProjection(
        String symbolId,
        String documentId,
        String versionId,
        String sectionId,
        String project,
        String domain,
        Set<String> permissions,
        SymbolKind kind,
        String name,
        String qualifiedName,
        Map<String, String> metadata
) {
    /** Copie défensivement les collections. */
    public SymbolProjection {
        permissions = Set.copyOf(permissions);
        metadata = Map.copyOf(metadata);
    }
}
