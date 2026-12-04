package com.coderforbi.projection.symbolic;

import com.coderforbi.projection.domain.ProjectionFilters;

import java.util.List;

/** Port de stockage et recherche des symboles. */
public interface SymbolProjectionRepository {
    /** Remplace le graphe symbolique d'une version. */
    void replaceVersion(String versionId, SymbolicProjectionResult result);
    /** Supprime le graphe d'une version. */
    void deleteVersion(String versionId);
    /** Recherche un nom exact ou qualifié. */
    List<SymbolProjection> search(String query, ProjectionFilters filters, int limit);
}
