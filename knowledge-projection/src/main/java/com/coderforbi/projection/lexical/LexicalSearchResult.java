package com.coderforbi.projection.lexical;

/** Résultat lexical accompagné d'un score explicable. */
public record LexicalSearchResult(
        LexicalProjection projection,
        double score,
        boolean exactMatch
) {
}
