package com.devai.agent;
import java.util.List;
/** Résultat immuable d'une session agentique. */
public record AgentRun(String taskId, AgentStatus status, int toolCalls,
                       List<TrajectoryStep> steps, String summary) {
    /** Copie défensivement la trajectoire. */
    public AgentRun { steps = List.copyOf(steps); }
}
