package com.coderforbi.knowledge.repository.impl;

import com.coderforbi.knowledge.domain.KnowledgeDocument;
import com.coderforbi.knowledge.domain.KnowledgeSourceType;
import com.coderforbi.knowledge.repository.KnowledgeDocumentRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Repository en mémoire thread-safe du premier incrément DEVAI-009. */
public final class InMemoryKnowledgeDocumentRepositoryImpl implements KnowledgeDocumentRepository {
    private final ConcurrentHashMap<String, KnowledgeDocument> documents = new ConcurrentHashMap<>();

    /** {@inheritDoc} */
    @Override
    public KnowledgeDocument save(KnowledgeDocument document) {
        documents.put(document.id(), document);
        return document;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<KnowledgeDocument> findById(String documentId) {
        return Optional.ofNullable(documents.get(documentId));
    }

    /** {@inheritDoc} */
    @Override
    public Optional<KnowledgeDocument> findBySource(KnowledgeSourceType type, String sourceReference) {
        return documents.values().stream()
                .filter(document -> document.sourceType() == type)
                .filter(document -> document.sourceReference().equals(sourceReference))
                .findFirst();
    }

    /** {@inheritDoc} */
    @Override
    public List<KnowledgeDocument> findByProject(String project) {
        return documents.values().stream()
                .filter(document -> document.project().equals(project))
                .sorted(Comparator.comparing(KnowledgeDocument::id))
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<KnowledgeDocument> findByDomain(String domain) {
        return documents.values().stream()
                .filter(document -> document.domain().equals(domain))
                .sorted(Comparator.comparing(KnowledgeDocument::id))
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<KnowledgeDocument> findAll() {
        return documents.values().stream()
                .sorted(Comparator.comparing(KnowledgeDocument::id))
                .toList();
    }
}
