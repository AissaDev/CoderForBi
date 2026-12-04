package com.coderforbi.ingestion.domain;

import java.nio.file.Path;
import java.util.Locale;

/** Formats de source compris par le pipeline d'ingestion initial. */
public enum SourceFormat {
    MARKDOWN,
    PLAIN_TEXT,
    JAVA_SOURCE,
    MAVEN_POM;

    /**
     * Détecte le format à partir du nom de fichier.
     *
     * @param path chemin logique de la source
     * @return format détecté
     */
    public static SourceFormat detect(Path path) {
        if (path == null || path.getFileName() == null) {
            throw new IllegalArgumentException("Le chemin source est obligatoire");
        }
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.equals("pom.xml")) {
            return MAVEN_POM;
        }
        if (name.endsWith(".md") || name.endsWith(".markdown")) {
            return MARKDOWN;
        }
        if (name.endsWith(".java")) {
            return JAVA_SOURCE;
        }
        if (name.endsWith(".txt")) {
            return PLAIN_TEXT;
        }
        throw new IllegalArgumentException("Format source non supporté : " + name);
    }
}
