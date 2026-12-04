package com.coderforbi.projection.symbolic;

/** Relation orientée entre deux identifiants symboliques. */
public record SymbolRelation(
        String relationId,
        String sourceSymbolId,
        String targetReference,
        SymbolRelationType type
) {
}
