package com.coderforbi.projection.service;

import com.coderforbi.projection.domain.ProjectionSourceDocument;

/** Orchestre la reconstruction atomique des trois projections. */
public interface KnowledgeProjectionService {
    /** Reconstruit les projections lexicales, vectorielles et symboliques de la version. */
    ProjectionSummary rebuild(ProjectionSourceDocument source);
    /** Supprime toutes les projections de la version. */
    void deleteVersion(String versionId);
}
