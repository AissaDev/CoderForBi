package com.devai.agent.planner;

import com.devai.agent.TrajectoryStep;
import com.devai.agent.budget.LanguageModelExecutionProfile;

import java.util.List;
import java.util.Set;

/**
 * Contexte minimal transmis au modèle pour produire la prochaine décision.
 *
 * @param taskId identifiant de la tâche
 * @param request demande utilisateur
 * @param allowedTools outils autorisés
 * @param forbiddenTools outils interdits
 * @param executionProfile profil local, externe ou personnalisé
 * @param llmCallsLimited indique si les appels LLM sont limités
 * @param toolCallsLimited indique si les appels d'outils sont limités
 * @param maximumToolCalls limite effective, ou null
 * @param executedToolCalls appels déjà consommés
 * @param remainingToolCalls appels restants, ou null en mode non limité
 * @param loopProtectionEnabled indique si la détection de boucle reste active
 * @param steps trajectoire courante
 */
public record AgentPlanningContext(
        String taskId,
        String request,
        Set<String> allowedTools,
        Set<String> forbiddenTools,
        LanguageModelExecutionProfile executionProfile,
        boolean llmCallsLimited,
        boolean toolCallsLimited,
        Integer maximumToolCalls,
        int executedToolCalls,
        Integer remainingToolCalls,
        boolean loopProtectionEnabled,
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
