package com.devai.agent;
import java.util.Set;
/** Tâche normalisée confiée au moteur agentique. */
public record AgentTask(String id, String request, int maxToolCalls, Set<String> allowedTools,
                        Set<String> forbiddenTools, boolean knowledgeConflict) {
    /** Valide et copie défensivement les informations de la tâche. */
    public AgentTask {
        if (id == null || id.isBlank() || request == null || request.isBlank()) {
            throw new IllegalArgumentException("Identité et demande obligatoires");
        }
        if (maxToolCalls < 1) throw new IllegalArgumentException("Budget invalide");
        allowedTools = Set.copyOf(allowedTools);
        forbiddenTools = Set.copyOf(forbiddenTools);
    }
}
