package com.devai.agent;

import java.util.Set;

/**
 * Tâche normalisée confiée au moteur agentique.
 *
 * @param id identifiant de la tâche
 * @param request demande à traiter
 * @param maxToolCalls limite d'outils, ou zéro pour une limite désactivée
 * @param allowedTools outils autorisés
 * @param forbiddenTools outils interdits
 * @param knowledgeConflict indique la présence d'un conflit métier bloquant
 */
public record AgentTask(
        String id,
        String request,
        int maxToolCalls,
        Set<String> allowedTools,
        Set<String> forbiddenTools,
        boolean knowledgeConflict
) {
    /**
     * Valide et copie défensivement les informations de la tâche.
     */
    public AgentTask {
        if (id == null || id.isBlank() || request == null || request.isBlank()) {
            throw new IllegalArgumentException("Identité et demande obligatoires");
        }
        if (maxToolCalls < 0) {
            throw new IllegalArgumentException("Le budget ne peut pas être négatif");
        }
        allowedTools = Set.copyOf(allowedTools);
        forbiddenTools = Set.copyOf(forbiddenTools);
    }

    /**
     * Indique si la tâche porte une limite stricte d'appels d'outils.
     *
     * @return vrai lorsque la limite est active
     */
    public boolean toolCallsLimited() {
        return maxToolCalls > 0;
    }
}
