package com.devai.agent;
/** Fournit les décisions successives d'une session. */
public interface AgentPlanner {
    /** Produit la décision correspondant au nombre d'étapes déjà exécutées. */
    AgentDecision next(int executedSteps);
}
