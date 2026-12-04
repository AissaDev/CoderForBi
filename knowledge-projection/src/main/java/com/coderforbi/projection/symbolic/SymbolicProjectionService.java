package com.coderforbi.projection.symbolic;

import com.coderforbi.projection.domain.ProjectionSourceDocument;

/** Produit les symboles et relations reconstruisibles d'un document. */
public interface SymbolicProjectionService {
    /** Projette les sections connues vers un graphe symbolique local. */
    SymbolicProjectionResult project(ProjectionSourceDocument source);
}
