package com.coderforbi.ingestion.exception;

/** Signale une source invalide ou impossible à analyser. */
public final class DocumentParsingException extends RuntimeException {
    /** Crée une erreur de parsing fonctionnelle. */
    public DocumentParsingException(String message) {
        super(message);
    }

    /** Crée une erreur de parsing avec sa cause technique. */
    public DocumentParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
