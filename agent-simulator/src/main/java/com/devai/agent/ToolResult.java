package com.devai.agent;

import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.TechnicalValidationEvidence;

import java.util.List;

/**
 * Résultat structuré d'un outil, enrichi des preuves produites par l'exécution.
 *
 * @param status statut de l'appel
 * @param summary résumé du résultat
 * @param technicalValidations preuves des contrôles techniques
 * @param businessCriteria preuves relatives aux critères métier
 */
public record ToolResult(
        ToolStatus status,
        String summary,
        List<TechnicalValidationEvidence> technicalValidations,
        List<BusinessCriterionEvidence> businessCriteria
) {
    /**
     * Valide et copie défensivement les preuves.
     */
    public ToolResult {
        if (status == null) {
            throw new IllegalArgumentException("Le statut de l'outil est obligatoire");
        }
        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("Le résumé de l'outil est obligatoire");
        }
        technicalValidations = technicalValidations == null
                ? List.of()
                : List.copyOf(technicalValidations);
        businessCriteria = businessCriteria == null
                ? List.of()
                : List.copyOf(businessCriteria);
    }

    /**
     * Conserve la compatibilité avec un résultat ne produisant aucune preuve.
     *
     * @param status statut de l'appel
     * @param summary résumé du résultat
     */
    public ToolResult(ToolStatus status, String summary) {
        this(status, summary, List.of(), List.of());
    }

    /**
     * Produit un résultat réussi sans preuve additionnelle.
     *
     * @param summary résumé du succès
     * @return résultat réussi
     */
    public static ToolResult success(String summary) {
        return new ToolResult(ToolStatus.SUCCEEDED, summary);
    }

    /**
     * Produit un résultat réussi avec des preuves structurées.
     *
     * @param summary résumé du succès
     * @param technicalValidations validations techniques produites
     * @param businessCriteria critères métier évalués
     * @return résultat réussi enrichi
     */
    public static ToolResult successWithEvidence(
            String summary,
            List<TechnicalValidationEvidence> technicalValidations,
            List<BusinessCriterionEvidence> businessCriteria
    ) {
        return new ToolResult(
                ToolStatus.SUCCEEDED,
                summary,
                technicalValidations,
                businessCriteria
        );
    }

    /**
     * Produit un résultat en échec sans preuve additionnelle.
     *
     * @param summary résumé de l'échec
     * @return résultat en échec
     */
    public static ToolResult failure(String summary) {
        return new ToolResult(ToolStatus.FAILED, summary);
    }
}
