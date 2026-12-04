package com.coderforbi.knowledge.exception;

/** Signale l'ajout d'un contenu déjà versionné. */
public final class DuplicateKnowledgeContentException extends KnowledgeGovernanceException {
    /** Crée l'exception pour le document concerné. */
    public DuplicateKnowledgeContentException(String documentId) {
        super("Le contenu existe déjà pour le document : " + documentId);
    }
}
