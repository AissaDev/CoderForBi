package com.coderforbi.projection.service;

/** Résumé auditable d'une reconstruction de projections. */
public record ProjectionSummary(
        String documentId,
        String versionId,
        int lexicalCount,
        int vectorCount,
        int symbolCount,
        int relationCount
) {
}
