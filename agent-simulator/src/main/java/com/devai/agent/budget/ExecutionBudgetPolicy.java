package com.devai.agent.budget;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentTask;

/**
 * Politique indépendante du fournisseur pour encadrer les appels LLM et outils.
 *
 * @param profile profil fonctionnel
 * @param llmCallsLimited indique si le nombre d'appels LLM est limité
 * @param maximumLlmCalls maximum d'appels LLM lorsque la limite est active
 * @param toolCallsLimited indique si le nombre d'appels d'outils est limité
 * @param maximumToolCalls maximum optionnel remplaçant la limite de la tâche
 * @param loopProtectionEnabled maintient les protections de sûreté
 * @param maximumIdenticalDecisions répétitions identiques tolérées
 * @param maximumConsecutiveFailures échecs consécutifs tolérés
 */
public record ExecutionBudgetPolicy(
        LanguageModelExecutionProfile profile,
        boolean llmCallsLimited,
        Integer maximumLlmCalls,
        boolean toolCallsLimited,
        Integer maximumToolCalls,
        boolean loopProtectionEnabled,
        int maximumIdenticalDecisions,
        int maximumConsecutiveFailures
) {
    /**
     * Valide la cohérence de la politique.
     */
    public ExecutionBudgetPolicy {
        if (profile == null) {
            throw new IllegalArgumentException("Le profil d'exécution est obligatoire");
        }
        if (llmCallsLimited && (maximumLlmCalls == null || maximumLlmCalls < 1)) {
            throw new IllegalArgumentException("Une limite LLM positive est obligatoire");
        }
        if (toolCallsLimited && maximumToolCalls != null && maximumToolCalls < 1) {
            throw new IllegalArgumentException("La limite d'outils doit être positive");
        }
        if (maximumIdenticalDecisions < 1 || maximumConsecutiveFailures < 1) {
            throw new IllegalArgumentException("Les seuils de sûreté doivent être positifs");
        }
    }

    /**
     * Profil local sans limite stricte d'appels, mais avec protection contre les boucles.
     *
     * @return politique locale détendue
     */
    public static ExecutionBudgetPolicy localRelaxed() {
        return new ExecutionBudgetPolicy(
                LanguageModelExecutionProfile.LOCAL_RELAXED,
                false,
                null,
                false,
                null,
                true,
                3,
                5
        );
    }

    /**
     * Profil externe limitant les appels afin de contrôler coût et quotas.
     *
     * @return politique externe stricte
     */
    public static ExecutionBudgetPolicy externalStrict() {
        return new ExecutionBudgetPolicy(
                LanguageModelExecutionProfile.EXTERNAL_STRICT,
                true,
                10,
                true,
                null,
                true,
                2,
                3
        );
    }

    /**
     * Indique si un nouvel appel LLM est autorisé.
     *
     * <p>Le nombre d'étapes constitue actuellement le compteur déterministe
     * disponible avant l'introduction d'une session LLM persistée.</p>
     *
     * @param currentRun état courant
     * @return vrai si l'appel est autorisé
     */
    public boolean isLlmCallAllowed(AgentRun currentRun) {
        return !llmCallsLimited || currentRun.steps().size() < maximumLlmCalls;
    }

    /**
     * Indique si un nouvel appel d'outil est autorisé.
     *
     * @param task tâche courante
     * @param currentRun état courant
     * @return vrai si l'appel est autorisé
     */
    public boolean isToolCallAllowed(AgentTask task, AgentRun currentRun) {
        if (!toolCallsLimited) {
            return true;
        }
        int limit = maximumToolCalls != null
                ? maximumToolCalls
                : task.maxToolCalls();
        return limit == 0 || currentRun.toolCalls() < limit;
    }

    /**
     * Retourne le budget d'outils restant, ou {@code null} en mode non limité.
     *
     * @param task tâche courante
     * @param currentRun état courant
     * @return budget restant ou null
     */
    public Integer remainingToolCalls(AgentTask task, AgentRun currentRun) {
        if (!toolCallsLimited) {
            return null;
        }
        int limit = maximumToolCalls != null
                ? maximumToolCalls
                : task.maxToolCalls();
        return limit == 0 ? null : Math.max(0, limit - currentRun.toolCalls());
    }
}
