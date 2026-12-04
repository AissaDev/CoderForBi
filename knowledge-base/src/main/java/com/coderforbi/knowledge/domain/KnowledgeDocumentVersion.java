package com.coderforbi.knowledge.domain;

import java.time.Instant;

/**
 * Version immuable d'un document de connaissance.
 *
 * @param versionId identité de version
 * @param status statut de gouvernance
 * @param content contenu original
 * @param contentType type MIME
 * @param checksumSha256 empreinte du contenu normalisé
 * @param validFrom début d'applicabilité
 * @param validUntil fin d'applicabilité facultative
 * @param provenance provenance documentaire
 * @param createdAt date de création
 * @param createdBy auteur de la version
 */
public record KnowledgeDocumentVersion(
        KnowledgeVersionId versionId,
        KnowledgeDocumentStatus status,
        String content,
        String contentType,
        String checksumSha256,
        Instant validFrom,
        Instant validUntil,
        KnowledgeProvenance provenance,
        Instant createdAt,
        String createdBy
) {
    /** Valide les invariants d'une version documentaire. */
    public KnowledgeDocumentVersion {
        if (versionId == null || status == null || provenance == null || createdAt == null) {
            throw new IllegalArgumentException("Identité, statut, provenance et date sont obligatoires");
        }
        requireText(content, "Le contenu est obligatoire");
        requireText(contentType, "Le type de contenu est obligatoire");
        requireText(checksumSha256, "Le checksum SHA-256 est obligatoire");
        requireText(createdBy, "L'auteur de la version est obligatoire");
        if (validFrom != null && validUntil != null && validUntil.isBefore(validFrom)) {
            throw new IllegalArgumentException("validUntil ne peut pas précéder validFrom");
        }
    }

    /** Retourne une copie portant un nouveau statut. */
    public KnowledgeDocumentVersion withStatus(KnowledgeDocumentStatus newStatus) {
        return new KnowledgeDocumentVersion(
                versionId,
                newStatus,
                content,
                contentType,
                checksumSha256,
                validFrom,
                validUntil,
                provenance,
                createdAt,
                createdBy
        );
    }

    /** Indique si la version couvre la date fournie. */
    public boolean isApplicableAt(Instant date) {
        if (date == null) {
            throw new IllegalArgumentException("La date d'application est obligatoire");
        }
        boolean afterStart = validFrom == null || !date.isBefore(validFrom);
        boolean beforeEnd = validUntil == null || !date.isAfter(validUntil);
        return afterStart && beforeEnd;
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
