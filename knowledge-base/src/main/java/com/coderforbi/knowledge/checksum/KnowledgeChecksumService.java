package com.coderforbi.knowledge.checksum;

/** Calcule l'identité cryptographique d'un contenu documentaire. */
public interface KnowledgeChecksumService {
    /** Calcule un SHA-256 hexadécimal après normalisation des fins de ligne. */
    String calculateSha256(String content);
}
