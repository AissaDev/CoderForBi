package com.devai.agent.planner;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentTask;
import com.devai.agent.budget.ExecutionBudgetPolicy;

/**
 * Construit le contexte courant du planificateur LLM.
 */
public final class AgentPlanningContextFactory {

    /**
     * Crée un contexte conforme à la politique d'exécution.
     *
     * @param task tâche en cours
     * @param currentRun état courant
     * @param policy politique du fournisseur
     * @return contexte destiné au modèle
     */
    public AgentPlanningContext create(
            AgentTask task,
            AgentRun currentRun,
            ExecutionBudgetPolicy policy
    ) {
        Integer remaining = policy.remainingToolCalls(task, currentRun);
        Integer maximum = policy.toolCallsLimited()
                ? policy.maximumToolCalls() != null
                    ? policy.maximumToolCalls()
                    : task.maxToolCalls() == 0 ? null : task.maxToolCalls()
                : null;
        return new AgentPlanningContext(
                task.id(),
                task.request(),
                task.allowedTools(),
                task.forbiddenTools(),
                policy.profile(),
                policy.llmCallsLimited(),
                policy.toolCallsLimited(),
                maximum,
                currentRun.toolCalls(),
                remaining,
                policy.loopProtectionEnabled(),
                currentRun.steps()
        );
    }
}
