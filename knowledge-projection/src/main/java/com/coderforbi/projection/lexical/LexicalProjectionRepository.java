package com.coderforbi.projection.lexical;

import com.coderforbi.projection.domain.ProjectionFilters;

import java.util.Collection;
import java.util.List;

/** Port d'indexation et de recherche lexicale. */
public interface LexicalProjectionRepository {
    /** Remplace toutes les projections de la version documentaire. */
    void replaceVersion(String versionId, Collection<LexicalProjection> projections);
    /** Supprime toutes les projections d'une version. */
    void deleteVersion(String versionId);
    /** Recherche des termes ou identifiants exacts. */
    List<LexicalSearchResult> search(String query, ProjectionFilters filters, int limit);
}
