package com.coderforbi.knowledge.service;

import com.coderforbi.knowledge.domain.*;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

/** Cas d'utilisation du référentiel documentaire gouverné. */
public interface KnowledgeDocumentService {
    /** Crée un document avec sa version initiale DRAFT. */
    KnowledgeDocument createDocument(String id, String title, KnowledgeSourceType sourceType,
            String sourceReference, String project, String domain, String owner,
            Set<String> permissions, String content, String contentType,
            Instant validFrom, Instant validUntil, KnowledgeProvenance provenance, String createdBy);

    /** Ajoute une nouvelle version DRAFT lorsque le contenu est inédit. */
    KnowledgeDocument addVersion(String documentId, String content, String contentType,
            Instant validFrom, Instant validUntil, KnowledgeProvenance provenance, String createdBy);

    /** Valide une version DRAFT ou UNKNOWN. */
    KnowledgeDocument validateVersion(String documentId, int versionNumber);
    /** Déprécie une version VALIDATED. */
    KnowledgeDocument deprecateVersion(String documentId, int versionNumber);
    /** Archive une version selon les transitions autorisées. */
    KnowledgeDocument archiveVersion(String documentId, int versionNumber);
    /** Déclare une contradiction explicite entre deux documents. */
    KnowledgeDocument declareConflict(String sourceDocumentId, String targetDocumentId, String description);
    /** Recherche la version gouvernée applicable à une date. */
    Optional<KnowledgeDocumentVersion> findApplicableVersion(String documentId, Instant applicationDate);
}
