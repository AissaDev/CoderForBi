package com.devai.llm;

/**
 * Signale une erreur d'appel ou de protocole d'un modèle de langage.
 */
public final class LanguageModelException extends RuntimeException {

    /**
     * Crée une erreur fonctionnelle du client LLM.
     *
     * @param message description de l'erreur
     */
    public LanguageModelException(String message) {
        super(message);
    }

    /**
     * Crée une erreur fonctionnelle avec sa cause technique.
     *
     * @param message description de l'erreur
     * @param cause cause technique initiale
     */
    public LanguageModelException(String message, Throwable cause) {
        super(message, cause);
    }
}
