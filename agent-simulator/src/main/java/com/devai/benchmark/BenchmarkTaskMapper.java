package com.devai.benchmark;
import com.devai.agent.AgentTask;
import java.util.Set;
/** Convertit le contrat du benchmark vers le contrat du moteur. */
public final class BenchmarkTaskMapper {
    /** Convertit une tâche JSON et détecte les sources contradictoires. */
    public AgentTask map(BenchmarkTaskDTO source) {
        boolean conflict = source.knowledgeContext() != null
                && source.knowledgeContext().sources() != null
                && source.knowledgeContext().sources().stream()
                .anyMatch(item -> "CONFLICTING".equals(item.trustStatus()));
        int maxCalls = source.budgets() == null ? 1 : source.budgets().maxToolCalls();
        return new AgentTask(source.id(), source.request(), maxCalls,
                Set.copyOf(source.allowedTools()), Set.copyOf(source.forbiddenActions()), conflict);
    }
}
