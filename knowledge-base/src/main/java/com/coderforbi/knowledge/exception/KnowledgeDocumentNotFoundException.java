package com.coderforbi.knowledge.exception;

/** Signale l'absence d'un document demandé. */
public final class KnowledgeDocumentNotFoundException extends KnowledgeGovernanceException {
    /** Crée l'exception pour l'identifiant absent. */
    public KnowledgeDocumentNotFoundException(String documentId) {
        super("Document de connaissance introuvable : " + documentId);
    }
}
