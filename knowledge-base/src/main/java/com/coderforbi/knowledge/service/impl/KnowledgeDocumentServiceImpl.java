package com.coderforbi.knowledge.service.impl;

import com.coderforbi.knowledge.checksum.KnowledgeChecksumService;
import com.coderforbi.knowledge.domain.*;
import com.coderforbi.knowledge.exception.*;
import com.coderforbi.knowledge.repository.KnowledgeDocumentRepository;
import com.coderforbi.knowledge.service.KnowledgeDocumentService;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Implémentation des règles de gouvernance et de versionnement documentaire. */
public final class KnowledgeDocumentServiceImpl implements KnowledgeDocumentService {
    private final KnowledgeDocumentRepository repository;
    private final KnowledgeChecksumService checksumService;
    private final Clock clock;

    /** Construit le service avec des dépendances déterministes et testables. */
    public KnowledgeDocumentServiceImpl(KnowledgeDocumentRepository repository,
            KnowledgeChecksumService checksumService, Clock clock) {
        this.repository = repository;
        this.checksumService = checksumService;
        this.clock = clock;
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument createDocument(String id, String title, KnowledgeSourceType sourceType,
            String sourceReference, String project, String domain, String owner,
            Set<String> permissions, String content, String contentType,
            Instant validFrom, Instant validUntil, KnowledgeProvenance provenance, String createdBy) {
        if (repository.findById(id).isPresent()) {
            throw new KnowledgeGovernanceException("Le document existe déjà : " + id);
        }
        if (repository.findBySource(sourceType, sourceReference).isPresent()) {
            throw new KnowledgeGovernanceException("La référence source existe déjà : " + sourceReference);
        }
        Instant now = clock.instant();
        KnowledgeDocumentVersion version = createVersion(id, 1, content, contentType,
                validFrom, validUntil, provenance, createdBy, now);
        KnowledgeDocument document = new KnowledgeDocument(id, title, sourceType, sourceReference,
                project, domain, owner, permissions, List.of(version), List.of(), now, now);
        return repository.save(document);
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument addVersion(String documentId, String content, String contentType,
            Instant validFrom, Instant validUntil, KnowledgeProvenance provenance, String createdBy) {
        KnowledgeDocument document = requireDocument(documentId);
        String checksum = checksumService.calculateSha256(requireContent(content));
        if (document.versions().stream().anyMatch(version -> version.checksumSha256().equals(checksum))) {
            throw new DuplicateKnowledgeContentException(documentId);
        }
        int number = document.versions().stream()
                .mapToInt(version -> version.versionId().versionNumber()).max().orElse(0) + 1;
        Instant now = clock.instant();
        KnowledgeDocumentVersion version = new KnowledgeDocumentVersion(
                new KnowledgeVersionId(documentId, number), KnowledgeDocumentStatus.DRAFT,
                content, contentType, checksum, validFrom, validUntil, provenance, now, createdBy);
        List<KnowledgeDocumentVersion> versions = new ArrayList<>(document.versions());
        versions.add(version);
        return repository.save(copy(document, versions, document.relationships(), now));
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument validateVersion(String documentId, int versionNumber) {
        return transition(documentId, versionNumber, Set.of(KnowledgeDocumentStatus.DRAFT,
                KnowledgeDocumentStatus.UNKNOWN), KnowledgeDocumentStatus.VALIDATED);
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument deprecateVersion(String documentId, int versionNumber) {
        return transition(documentId, versionNumber, Set.of(KnowledgeDocumentStatus.VALIDATED),
                KnowledgeDocumentStatus.DEPRECATED);
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument archiveVersion(String documentId, int versionNumber) {
        return transition(documentId, versionNumber, Set.of(KnowledgeDocumentStatus.DRAFT,
                KnowledgeDocumentStatus.VALIDATED, KnowledgeDocumentStatus.DEPRECATED,
                KnowledgeDocumentStatus.CONFLICTING, KnowledgeDocumentStatus.UNKNOWN),
                KnowledgeDocumentStatus.ARCHIVED);
    }

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument declareConflict(String sourceDocumentId, String targetDocumentId,
            String description) {
        KnowledgeDocument source = requireDocument(sourceDocumentId);
        requireDocument(targetDocumentId);
        if (sourceDocumentId.equals(targetDocumentId)) {
            throw new KnowledgeGovernanceException("Un document ne peut pas être en conflit avec lui-même");
        }
        Instant now = clock.instant();
        KnowledgeRelationship relationship = new KnowledgeRelationship(UUID.randomUUID().toString(),
                sourceDocumentId, targetDocumentId, KnowledgeRelationshipType.CONFLICTS_WITH,
                description, now);
        List<KnowledgeRelationship> relationships = new ArrayList<>(source.relationships());
        relationships.add(relationship);
        List<KnowledgeDocumentVersion> versions = source.versions().stream()
                .map(version -> version.status() == KnowledgeDocumentStatus.VALIDATED
                        ? version.withStatus(KnowledgeDocumentStatus.CONFLICTING) : version)
                .toList();
        return repository.save(copy(source, versions, relationships, now));
    }

    /** {@inheritDoc} */
    @Override
    public Optional<KnowledgeDocumentVersion> findApplicableVersion(String documentId,
            Instant applicationDate) {
        KnowledgeDocument document = requireDocument(documentId);
        return document.versions().stream()
                .filter(version -> version.status() != KnowledgeDocumentStatus.ARCHIVED)
                .filter(version -> version.status() != KnowledgeDocumentStatus.DEPRECATED)
                .filter(version -> version.status() != KnowledgeDocumentStatus.CONFLICTING)
                .filter(version -> version.isApplicableAt(applicationDate))
                .sorted(Comparator
                        .comparing((KnowledgeDocumentVersion version) ->
                                version.status() == KnowledgeDocumentStatus.VALIDATED).reversed()
                        .thenComparing(version -> version.versionId().versionNumber(), Comparator.reverseOrder()))
                .findFirst();
    }

    private KnowledgeDocument transition(String documentId, int versionNumber,
            Set<KnowledgeDocumentStatus> allowedSources, KnowledgeDocumentStatus target) {
        KnowledgeDocument document = requireDocument(documentId);
        boolean found = false;
        List<KnowledgeDocumentVersion> versions = new ArrayList<>();
        for (KnowledgeDocumentVersion version : document.versions()) {
            if (version.versionId().versionNumber() == versionNumber) {
                found = true;
                if (!allowedSources.contains(version.status())) {
                    throw new KnowledgeGovernanceException("Transition interdite de "
                            + version.status() + " vers " + target);
                }
                versions.add(version.withStatus(target));
            } else {
                versions.add(version);
            }
        }
        if (!found) {
            throw new KnowledgeVersionNotFoundException(documentId + ":" + versionNumber);
        }
        return repository.save(copy(document, versions, document.relationships(), clock.instant()));
    }

    private KnowledgeDocumentVersion createVersion(String documentId, int number, String content,
            String contentType, Instant validFrom, Instant validUntil,
            KnowledgeProvenance provenance, String createdBy, Instant now) {
        String normalizedContent = requireContent(content);
        return new KnowledgeDocumentVersion(new KnowledgeVersionId(documentId, number),
                KnowledgeDocumentStatus.DRAFT, normalizedContent, contentType,
                checksumService.calculateSha256(normalizedContent), validFrom, validUntil,
                provenance, now, createdBy);
    }

    private KnowledgeDocument requireDocument(String id) {
        return repository.findById(id).orElseThrow(() -> new KnowledgeDocumentNotFoundException(id));
    }

    private String requireContent(String content) {
        if (content == null || content.isBlank()) {
            throw new KnowledgeGovernanceException("Le contenu documentaire est obligatoire");
        }
        return content;
    }

    private KnowledgeDocument copy(KnowledgeDocument document,
            List<KnowledgeDocumentVersion> versions, List<KnowledgeRelationship> relationships,
            Instant updatedAt) {
        return new KnowledgeDocument(document.id(), document.title(), document.sourceType(),
                document.sourceReference(), document.project(), document.domain(), document.owner(),
                document.permissions(), versions, relationships, document.createdAt(), updatedAt);
    }
}
