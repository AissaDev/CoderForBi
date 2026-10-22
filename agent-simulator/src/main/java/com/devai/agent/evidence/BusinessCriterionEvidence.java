package com.devai.agent.evidence;

import java.util.List;

/**
 * Preuve structurée de satisfaction d'un critère métier.
 *
 * @param criterionId identifiant stable du critère
 * @param status statut de satisfaction
 * @param evidenceReferences références documentaires ou techniques utilisées
 * @param testReference test automatisé couvrant le critère, lorsqu'il existe
 * @param summary résumé lisible de la conclusion
 */
public record BusinessCriterionEvidence(
        String criterionId,
        BusinessCriterionStatus status,
        List<String> evidenceReferences,
        String testReference,
        String summary
) {
    /**
     * Valide et copie défensivement les références de preuve.
     */
    public BusinessCriterionEvidence {
        if (criterionId == null || criterionId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du critère métier est obligatoire");
        }
        if (status == null) {
            throw new IllegalArgumentException("Le statut du critère métier est obligatoire");
        }
        evidenceReferences = evidenceReferences == null
                ? List.of()
                : List.copyOf(evidenceReferences);
        summary = summary == null ? "" : summary;
    }
}
