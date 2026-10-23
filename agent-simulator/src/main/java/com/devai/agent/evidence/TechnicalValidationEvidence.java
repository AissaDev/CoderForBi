package com.devai.agent.evidence;

/**
 * Preuve structurée d'un contrôle technique.
 *
 * @param name nom stable du contrôle, par exemple {@code UNIT_TESTS}
 * @param required indique si le contrôle est obligatoire pour la tâche
 * @param status résultat du contrôle
 * @param evidenceReference référence du rapport ou de l'artefact produit
 * @param summary résumé lisible du résultat
 */
public record TechnicalValidationEvidence(
        String name,
        boolean required,
        TechnicalValidationStatus status,
        String evidenceReference,
        String summary
) {
    /**
     * Valide les informations minimales de la preuve.
     */
    public TechnicalValidationEvidence {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du contrôle technique est obligatoire");
        }
        if (status == null) {
            throw new IllegalArgumentException("Le statut du contrôle technique est obligatoire");
        }
        summary = summary == null ? "" : summary;
    }
}
