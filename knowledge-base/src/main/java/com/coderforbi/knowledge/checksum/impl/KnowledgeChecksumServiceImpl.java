package com.coderforbi.knowledge.checksum.impl;

import com.coderforbi.knowledge.checksum.KnowledgeChecksumService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Implémentation JDK du calcul SHA-256 documentaire. */
public final class KnowledgeChecksumServiceImpl implements KnowledgeChecksumService {
    /** {@inheritDoc} */
    @Override
    public String calculateSha256(String content) {
        if (content == null) {
            throw new IllegalArgumentException("Le contenu ne peut pas être null");
        }
        String normalized = content.replace("\r\n", "\n").replace('\r', '\n');
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(normalized.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponible dans le JDK", exception);
        }
    }
}
