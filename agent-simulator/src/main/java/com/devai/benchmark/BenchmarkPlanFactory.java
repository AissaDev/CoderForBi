package com.devai.benchmark;
import com.devai.agent.AgentDecision;
import com.devai.agent.AgentPlanner;
import com.devai.agent.ScriptedAgentPlanner;
import java.util.List;
/** Construit un plan simulé à partir des outils autorisés de la tâche. */
public final class BenchmarkPlanFactory {
    /** Produit une décision par outil autorisé, dans l'ordre documentaire. */
    public AgentPlanner create(BenchmarkTaskDTO task) {
        List<AgentDecision> decisions = task.allowedTools().stream()
                .map(tool -> AgentDecision.call(tool, "Exécuter l'intention déclarée par le benchmark"))
                .toList();
        return new ScriptedAgentPlanner(decisions);
    }
}
