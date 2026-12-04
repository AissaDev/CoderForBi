package com.coderforbi.knowledge.repository;

import com.coderforbi.knowledge.domain.KnowledgeDocument;
import com.coderforbi.knowledge.domain.KnowledgeSourceType;

import java.util.List;
import java.util.Optional;

/** Port de persistance du référentiel documentaire. */
public interface KnowledgeDocumentRepository {
    /** Enregistre ou remplace un agrégat documentaire. */
    KnowledgeDocument save(KnowledgeDocument document);
    /** Recherche par identité interne. */
    Optional<KnowledgeDocument> findById(String documentId);
    /** Recherche par identité dans le système source. */
    Optional<KnowledgeDocument> findBySource(KnowledgeSourceType type, String sourceReference);
    /** Recherche tous les documents d'un projet. */
    List<KnowledgeDocument> findByProject(String project);
    /** Recherche tous les documents d'un domaine. */
    List<KnowledgeDocument> findByDomain(String domain);
    /** Retourne tous les documents. */
    List<KnowledgeDocument> findAll();
}
