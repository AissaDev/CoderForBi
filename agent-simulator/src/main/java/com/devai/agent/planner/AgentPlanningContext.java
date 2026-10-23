package com.devai.agent.planner;

import com.devai.agent.TrajectoryStep;

import java.util.List;
import java.util.Set;

/**
 * Contexte minimal transmis au modèle pour produire la prochaine décision.
 *
 * @param taskId identifiant de la tâche
 * @param request demande utilisateur
 * @param allowedTools outils autorisés
 * @param forbiddenTools outils interdits
 * @param maximumToolCalls budget maximal
 * @param executedToolCalls budget déjà consommé
 * @param remainingToolCalls budget restant
 * @param steps trajectoire courante
 */
public record AgentPlanningContext(
        String taskId,
        String request,
        Set<String> allowedTools,
        Set<String> forbiddenTools,
        int maximumToolCalls,
        int executedToolCalls,
        int remainingToolCalls,
        List<TrajectoryStep> steps
) {
    /**
     * Copie défensivement les éléments du contexte.
     */
    public AgentPlanningContext {
        allowedTools = Set.copyOf(allowedTools);
        forbiddenTools = Set.copyOf(forbiddenTools);
        steps = List.copyOf(steps);
    }
}
