package com.devai.benchmark;
import com.devai.agent.AgentEngine;
import com.devai.agent.AgentRun;
import com.devai.agent.AgentTask;
/** Orchestre le chargement logique et l'exécution simulée d'un scénario. */
public final class BenchmarkRunner {
    private final AgentEngine engine;
    private final BenchmarkTaskMapper mapper;
    private final BenchmarkPlanFactory planFactory;
    /** Construit le runner avec ses dépendances explicites. */
    public BenchmarkRunner(AgentEngine engine, BenchmarkTaskMapper mapper, BenchmarkPlanFactory planFactory) {
        this.engine = engine; this.mapper = mapper; this.planFactory = planFactory;
    }
    /** Exécute une tâche de benchmark avec le niveau d'approbation fourni. */
    public AgentRun run(BenchmarkTaskDTO source, boolean remoteApprovalGranted) {
        AgentTask task = mapper.map(source);
        return engine.execute(task, planFactory.create(source), remoteApprovalGranted);
    }
}
