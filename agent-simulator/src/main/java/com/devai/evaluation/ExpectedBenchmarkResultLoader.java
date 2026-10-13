package com.devai.evaluation;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Charge un contrat de résultat attendu depuis un document JSON.
 */
public final class ExpectedBenchmarkResultLoader {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Charge le contrat attendu.
     *
     * @param path chemin du fichier JSON
     * @return contrat désérialisé
     */
    public ExpectedBenchmarkResultDTO load(Path path) {
        try {
            return objectMapper.readValue(path.toFile(), ExpectedBenchmarkResultDTO.class);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Résultat attendu illisible : " + path, exception);
        }
    }
}
