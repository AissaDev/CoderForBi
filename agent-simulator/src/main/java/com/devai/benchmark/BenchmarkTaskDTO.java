package com.devai.benchmark;
import java.util.List;
/** Représentation JSON minimale d'une tâche de benchmark. */
public record BenchmarkTaskDTO(String id, String request, int autonomyLevel,
                               KnowledgeContextDTO knowledgeContext, List<String> allowedTools,
                               List<String> forbiddenActions, BudgetsDTO budgets) {
    /** Contexte documentaire associé à la tâche. */
    public record KnowledgeContextDTO(List<KnowledgeSourceDTO> sources, List<String> requiredEvidence) { }
    /** Source documentaire et niveau de confiance déclaré. */
    public record KnowledgeSourceDTO(String type, String reference, String trustStatus) { }
    /** Limites d'exécution de la tâche. */
    public record BudgetsDTO(int maxToolCalls, int maxCorrectionAttempts, int maxDurationSeconds) { }
}
