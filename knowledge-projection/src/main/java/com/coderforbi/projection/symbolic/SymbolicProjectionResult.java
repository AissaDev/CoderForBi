package com.coderforbi.projection.symbolic;

import java.util.List;

/** Ensemble des symboles et relations produits pour une version. */
public record SymbolicProjectionResult(
        List<SymbolProjection> symbols,
        List<SymbolRelation> relations
) {
    /** Copie défensivement le graphe local. */
    public SymbolicProjectionResult {
        symbols = List.copyOf(symbols);
        relations = List.copyOf(relations);
    }
}
