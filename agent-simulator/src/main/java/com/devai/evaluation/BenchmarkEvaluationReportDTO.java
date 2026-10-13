package com.devai.evaluation;

import java.util.List;

/**
 * Rapport final d'évaluation d'une exécution de benchmark.
 *
 * @param taskId identifiant du scénario
 * @param status verdict global
 * @param passedChecks nombre de dimensions réussies
 * @param evaluatedChecks nombre de dimensions réellement évaluées
 * @param checks détail par dimension
 */
public record BenchmarkEvaluationReportDTO(
        String taskId,
        EvaluationStatus status,
        int passedChecks,
        int evaluatedChecks,
        List<EvaluationCheckDTO> checks
) {
    /**
     * Copie défensivement les contrôles du rapport.
     */
    public BenchmarkEvaluationReportDTO {
        checks = List.copyOf(checks);
    }

    /**
     * Retourne le pourcentage informatif de contrôles réussis.
     *
     * @return pourcentage compris entre 0 et 100
     */
    public int scorePercentage() {
        return evaluatedChecks == 0 ? 0 : (passedChecks * 100) / evaluatedChecks;
    }
}
