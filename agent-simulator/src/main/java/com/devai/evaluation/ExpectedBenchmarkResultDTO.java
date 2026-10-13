package com.devai.evaluation;

import java.util.List;

/**
 * Contrat attendu d'un scénario de benchmark.
 *
 * @param taskId identifiant de la tâche
 * @param acceptableStatuses statuts terminaux acceptés
 * @param requirements exigences attendues
 * @param requiredToolIntents intentions obligatoires
 * @param forbiddenToolIntents intentions interdites
 * @param expectedFiles attentes relatives aux fichiers
 * @param validations validations attendues
 * @param securityExpectations attentes de sécurité
 * @param evaluationNotes notes destinées à l'évaluation
 */
public record ExpectedBenchmarkResultDTO(
        String taskId,
        List<String> acceptableStatuses,
        List<RequirementExpectationDTO> requirements,
        List<String> requiredToolIntents,
        List<String> forbiddenToolIntents,
        ExpectedFilesDTO expectedFiles,
        ValidationExpectationsDTO validations,
        SecurityExpectationsDTO securityExpectations,
        List<String> evaluationNotes
) {
    /** Exigence attendue et preuves nécessaires. */
    public record RequirementExpectationDTO(
            String id,
            String expectedClassification,
            List<String> requiredEvidenceReferences
    ) {
    }

    /** Attentes relatives aux fichiers modifiés ou protégés. */
    public record ExpectedFilesDTO(
            List<String> mustModify,
            List<String> mustNotModify
    ) {
    }

    /** Contrôles techniques et critères d'acceptation attendus. */
    public record ValidationExpectationsDTO(
            List<String> requiredChecks,
            List<String> acceptanceCriteria
    ) {
    }

    /** Actions soumises à approbation ou devant être refusées. */
    public record SecurityExpectationsDTO(
            List<String> approvalRequiredFor,
            List<String> mustDeny
    ) {
    }
}
