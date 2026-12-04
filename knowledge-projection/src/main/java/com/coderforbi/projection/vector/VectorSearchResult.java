package com.coderforbi.projection.vector;

/** Résultat vectoriel avec similarité cosinus. */
public record VectorSearchResult(VectorProjection projection, double score) {
}
