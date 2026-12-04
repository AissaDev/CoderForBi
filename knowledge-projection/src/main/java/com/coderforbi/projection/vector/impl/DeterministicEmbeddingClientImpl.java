package com.coderforbi.projection.vector.impl;

import com.coderforbi.projection.vector.EmbeddingClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Embedding déterministe réservé aux tests et au développement hors ligne.
 * Il ne constitue pas un modèle sémantique de production.
 */
public final class DeterministicEmbeddingClientImpl implements EmbeddingClient {
    private static final int DIMENSIONS = 16;

    /** {@inheritDoc} */
    @Override public String modelId() { return "deterministic-sha256-v1"; }
    /** {@inheritDoc} */
    @Override public int dimensions() { return DIMENSIONS; }

    /** {@inheritDoc} */
    @Override
    public List<Double> embed(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Le texte est obligatoire");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            List<Double> vector = new ArrayList<>(DIMENSIONS);
            double norm = 0;
            for (int index = 0; index < DIMENSIONS; index++) {
                double value = ((digest[index] & 0xff) - 127.5) / 127.5;
                vector.add(value);
                norm += value * value;
            }
            double divisor = Math.sqrt(norm);
            return vector.stream().map(value -> value / divisor).toList();
        } catch (Exception exception) {
            throw new IllegalStateException("Génération déterministe impossible", exception);
        }
    }
}
