package com.devai.agent;

import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.TechnicalValidationEvidence;

import java.util.List;

/**
 * Résultat immuable d'une session agentique avec ses preuves d'exécution.
 *
 * @param taskId identifiant de la tâche
 * @param status statut terminal ou de suspension
 * @param toolCalls nombre d'appels d'outils exécutés
 * @param steps trajectoire auditée
 * @param technicalValidations validations techniques collectées
 * @param businessCriteria critères métier évalués
 * @param summary résumé de la session
 */
public record AgentRun(
        String taskId,
        AgentStatus status,
        int toolCalls,
        List<TrajectoryStep> steps,
        List<TechnicalValidationEvidence> technicalValidations,
        List<BusinessCriterionEvidence> businessCriteria,
        String summary
) {
    /**
     * Valide et copie défensivement les collections du résultat.
     */
    public AgentRun {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de tâche est obligatoire");
        }
        if (status == null) {
            throw new IllegalArgumentException("Le statut de l'exécution est obligatoire");
        }
        steps = steps == null ? List.of() : List.copyOf(steps);
        technicalValidations = technicalValidations == null
                ? List.of()
                : List.copyOf(technicalValidations);
        businessCriteria = businessCriteria == null
                ? List.of()
                : List.copyOf(businessCriteria);
        summary = summary == null ? "" : summary;
    }

    /**
     * Conserve la compatibilité avec les exécutions historiques sans preuve.
     *
     * @param taskId identifiant de la tâche
     * @param status statut de l'exécution
     * @param toolCalls nombre d'appels
     * @param steps trajectoire
     * @param summary résumé
     */
    public AgentRun(
            String taskId,
            AgentStatus status,
            int toolCalls,
            List<TrajectoryStep> steps,
            String summary
    ) {
        this(taskId, status, toolCalls, steps, List.of(), List.of(), summary);
    }
}
