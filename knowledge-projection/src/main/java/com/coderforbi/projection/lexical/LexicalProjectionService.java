package com.coderforbi.projection.lexical;

import com.coderforbi.projection.domain.ProjectionSourceDocument;

import java.util.List;

/** Produit les projections lexicales d'un document structuré. */
public interface LexicalProjectionService {
    /** Produit une projection par section. */
    List<LexicalProjection> project(ProjectionSourceDocument source);
}
