package com.coderforbi.knowledge.exception;

/** Signale l'absence d'une version documentaire. */
public final class KnowledgeVersionNotFoundException extends KnowledgeGovernanceException {
    /** Crée l'exception pour l'identifiant de version absent. */
    public KnowledgeVersionNotFoundException(String versionId) {
        super("Version de connaissance introuvable : " + versionId);
    }
}
