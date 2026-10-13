package com.devai.agent;
/** Décision structurée produite par un planificateur. */
public record AgentDecision(String tool, String rationale, boolean complete) {
    /** Crée une décision d'appel d'outil. */
    public static AgentDecision call(String tool, String rationale) {
        return new AgentDecision(tool, rationale, false);
    }
    /** Crée une décision terminale. */
    public static AgentDecision complete(String rationale) {
        return new AgentDecision(null, rationale, true);
    }
}
