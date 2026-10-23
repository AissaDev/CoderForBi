package com.devai.agent;

import java.util.List;

/**
 * Planificateur déterministe utilisé par les tests et les benchmarks simulés.
 */
public final class ScriptedAgentPlanner implements AgentPlanner {

    private final List<AgentDecision> decisions;

    /**
     * Construit un plan simulé, éventuellement vide pour une tâche déjà bloquée.
     *
     * @param decisions décisions successives
     */
    public ScriptedAgentPlanner(List<AgentDecision> decisions) {
        this.decisions = List.copyOf(decisions);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AgentDecision next(AgentTask task, AgentRun currentRun) {
        int executedSteps = currentRun.steps().size();
        return executedSteps < decisions.size()
                ? decisions.get(executedSteps)
                : AgentDecision.complete("Plan simulé terminé");
    }
}
