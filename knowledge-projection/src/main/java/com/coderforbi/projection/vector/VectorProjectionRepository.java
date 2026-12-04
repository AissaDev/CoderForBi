package com.coderforbi.projection.vector;

import com.coderforbi.projection.domain.ProjectionFilters;

import java.util.Collection;
import java.util.List;

/** Port de stockage vectoriel reconstruisible. */
public interface VectorProjectionRepository {
    /** Remplace les projections d'une version. */
    void replaceVersion(String versionId, Collection<VectorProjection> projections);
    /** Supprime les projections d'une version. */
    void deleteVersion(String versionId);
    /** Recherche les voisins cosinus compatibles avec les filtres. */
    List<VectorSearchResult> search(List<Double> queryVector, ProjectionFilters filters, int limit);
}
