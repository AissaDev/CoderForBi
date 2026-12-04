package com.coderforbi.knowledge.domain;

/**
 * Identité stable d'une version documentaire.
 *
 * @param documentId identité du document
 * @param versionNumber numéro strictement positif
 */
public record KnowledgeVersionId(String documentId, int versionNumber) {
    /** Valide l'identité de version. */
    public KnowledgeVersionId {
        if (documentId == null || documentId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du document est obligatoire");
        }
        if (versionNumber < 1) {
            throw new IllegalArgumentException("Le numéro de version doit être positif");
        }
    }

    /** Retourne une représentation sérialisable stable. */
    @Override
    public String toString() {
        return documentId + ":" + versionNumber;
    }
}
