package com.coderforbi.projection.vector;

import com.coderforbi.projection.domain.ProjectionSourceDocument;

import java.util.List;

/** Produit les projections vectorielles d'un document. */
public interface VectorProjectionService {
    /** Génère une projection par section non vide. */
    List<VectorProjection> project(ProjectionSourceDocument source);
}
