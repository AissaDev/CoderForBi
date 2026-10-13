package com.devai.agent;
import java.util.List;
/** Planificateur déterministe utilisé avant l'intégration d'un LLM réel. */
public final class ScriptedAgentPlanner implements AgentPlanner {
    private final List<AgentDecision> decisions;
    /** Construit un plan simulé, éventuellement vide pour une tâche déjà bloquée. */
    public ScriptedAgentPlanner(List<AgentDecision> decisions) { this.decisions = List.copyOf(decisions); }
    /** {@inheritDoc} */
    @Override public AgentDecision next(int executedSteps) {
        return executedSteps < decisions.size()
                ? decisions.get(executedSteps)
                : AgentDecision.complete("Plan simulé terminé");
    }
}
