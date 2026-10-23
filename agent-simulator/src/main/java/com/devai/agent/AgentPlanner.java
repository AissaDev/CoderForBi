package com.devai.agent;

/**
 * Fournit les décisions successives d'une session agentique.
 */
public interface AgentPlanner {

    /**
     * Produit la prochaine décision à partir de la tâche et de l'état courant.
     *
     * @param task tâche en cours
     * @param currentRun état courant de la session
     * @return prochaine décision proposée
     */
    AgentDecision next(AgentTask task, AgentRun currentRun);
}
