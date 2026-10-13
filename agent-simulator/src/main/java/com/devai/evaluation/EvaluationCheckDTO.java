package com.devai.evaluation;

/**
 * Résultat détaillé d'une dimension d'évaluation.
 *
 * @param dimension dimension contrôlée
 * @param status statut du contrôle
 * @param message explication du résultat
 */
public record EvaluationCheckDTO(
        EvaluationDimension dimension,
        EvaluationStatus status,
        String message
) {
}
