package com.devai.dataset;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests unitaires du validateur du dataset agentique DEVAI.
 */
class DatasetValidatorTest {

    /**
     * Vérifie qu'un dépôt ne contenant aucun dataset est rejeté explicitement.
     */
    @Test
    void shouldRejectMissingDataset() {
        // Le validateur doit signaler l'absence du répertoire dataset/examples.
        Path missingDatasetRepository = Path.of("target", "absent");

        assertThrows(
                DatasetValidationException.class,
                () -> new DatasetValidator().validateRepository(missingDatasetRepository)
        );
    }
}
