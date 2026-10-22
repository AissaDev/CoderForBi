package com.devai.benchmark;

import com.devai.agent.AgentRun;
import com.devai.agent.TrajectoryStep;
import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.TechnicalValidationEvidence;

import java.util.List;

/**
 * Rapport JSON produit après l'exécution d'une tâche de benchmark.
 *
 * @param taskId identifiant de la tâche
 * @param status statut final
 * @param toolCalls nombre d'appels d'outils
 * @param steps trajectoire auditée
 * @param technicalValidations preuves techniques
 * @param businessCriteria preuves métier
 * @param summary résumé de l'exécution
 */
public record BenchmarkRunReportDTO(
        String taskId,
        String status,
        int toolCalls,
        List<TrajectoryStep> steps,
        List<TechnicalValidationEvidence> technicalValidations,
        List<BusinessCriterionEvidence> businessCriteria,
        String summary
) {
    /**
     * Convertit le résultat interne en rapport sérialisable.
     *
     * @param run résultat interne
     * @return rapport complet
     */
    public static BenchmarkRunReportDTO from(AgentRun run) {
        return new BenchmarkRunReportDTO(
                run.taskId(),
                run.status().name(),
                run.toolCalls(),
                run.steps(),
                run.technicalValidations(),
                run.businessCriteria(),
                run.summary()
        );
    }
}
