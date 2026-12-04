package com.coderforbi.knowledge.exception;

/** Signale une violation d'une règle de gouvernance documentaire. */
public class KnowledgeGovernanceException extends RuntimeException {
    /** Crée l'exception avec une description explicite. */
    public KnowledgeGovernanceException(String message) {
        super(message);
    }
}
