package com.devai.agent.planner;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentTask;

/**
 * Construit le contexte courant du planificateur LLM.
 */
public final class AgentPlanningContextFactory {

    /**
     * Crée un contexte borné par le budget de la tâche.
     *
     * @param task tâche en cours
     * @param currentRun état courant
     * @return contexte destiné au modèle
     */
    public AgentPlanningContext create(AgentTask task, AgentRun currentRun) {
        int remaining = Math.max(0, task.maxToolCalls() - currentRun.toolCalls());
        return new AgentPlanningContext(
                task.id(),
                task.request(),
                task.allowedTools(),
                task.forbiddenTools(),
                task.maxToolCalls(),
                currentRun.toolCalls(),
                remaining,
                currentRun.steps()
        );
    }
}
