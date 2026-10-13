package com.devai.benchmark;
import com.devai.agent.AgentRun;
import com.devai.agent.TrajectoryStep;
import java.util.List;
/** Rapport JSON produit après l'exécution d'une tâche de benchmark. */
public record BenchmarkRunReportDTO(String taskId, String status, int toolCalls,
                                    List<TrajectoryStep> steps, String summary) {
    /** Convertit le résultat interne en rapport sérialisable. */
    public static BenchmarkRunReportDTO from(AgentRun run) {
        return new BenchmarkRunReportDTO(run.taskId(), run.status().name(), run.toolCalls(), run.steps(), run.summary());
    }
}
