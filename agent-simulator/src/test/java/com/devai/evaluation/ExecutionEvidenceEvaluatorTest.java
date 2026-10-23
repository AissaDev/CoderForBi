package com.devai.evaluation;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentStatus;
import com.devai.agent.ToolStatus;
import com.devai.agent.TrajectoryStep;
import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.BusinessCriterionStatus;
import com.devai.agent.evidence.TechnicalValidationEvidence;
import com.devai.agent.evidence.TechnicalValidationStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests de l'évaluation des preuves techniques et métier.
 */
class ExecutionEvidenceEvaluatorTest {

    private final BenchmarkEvaluator evaluator = new BenchmarkEvaluator();

    /**
     * Vérifie que des preuves conformes rendent les six dimensions évaluables et réussies.
     */
    @Test
    void shouldPassTechnicalAndBusinessEvidence() {
        // Les preuves correspondent exactement aux contrôles et critères attendus.
        AgentRun run = new AgentRun(
                "TASK-EVIDENCE",
                AgentStatus.COMPLETED,
                1,
                List.of(new TrajectoryStep(
                        1,
                        "test.run_unit",
                        ToolStatus.SUCCEEDED,
                        "Tests réussis"
                )),
                List.of(new TechnicalValidationEvidence(
                        "UNIT_TESTS",
                        true,
                        TechnicalValidationStatus.PASSED,
                        "target/surefire-reports",
                        "Tests unitaires verts"
                )),
                List.of(new BusinessCriterionEvidence(
                        "AC-001",
                        BusinessCriterionStatus.SATISFIED,
                        List.of("BR-001"),
                        "ServiceTest#validatesRule",
                        "Critère couvert"
                )),
                "Validation terminée"
        );
        ExpectedBenchmarkResultDTO expected = expectedResult(
                List.of("UNIT_TESTS"),
                List.of("AC-001")
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(run, expected);

        assertEquals(EvaluationStatus.PASSED, report.status());
        assertEquals(6, report.evaluatedChecks());
        assertEquals(6, report.passedChecks());
        assertEquals(100, report.scorePercentage());
        assertEquals(
                EvaluationStatus.PASSED,
                statusOf(report, EvaluationDimension.TECHNICAL_VALIDATIONS)
        );
        assertEquals(
                EvaluationStatus.PASSED,
                statusOf(report, EvaluationDimension.BUSINESS_CRITERIA)
        );
    }

    /**
     * Vérifie qu'une validation technique obligatoire en échec produit un verdict global négatif.
     */
    @Test
    void shouldFailWhenRequiredTechnicalValidationFails() {
        // Le contrôle UNIT_TESTS est présent mais son statut est FAILED.
        AgentRun run = new AgentRun(
                "TASK-EVIDENCE",
                AgentStatus.COMPLETED,
                0,
                List.of(),
                List.of(new TechnicalValidationEvidence(
                        "UNIT_TESTS",
                        true,
                        TechnicalValidationStatus.FAILED,
                        "target/surefire-reports",
                        "Un test est en échec"
                )),
                List.of(new BusinessCriterionEvidence(
                        "AC-001",
                        BusinessCriterionStatus.SATISFIED,
                        List.of("BR-001"),
                        "ServiceTest#validatesRule",
                        "Critère couvert"
                )),
                "Validation incomplète"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                expectedResult(List.of("UNIT_TESTS"), List.of("AC-001"))
        );

        assertEquals(EvaluationStatus.FAILED, report.status());
        assertEquals(
                EvaluationStatus.FAILED,
                statusOf(report, EvaluationDimension.TECHNICAL_VALIDATIONS)
        );
    }

    /**
     * Vérifie qu'un critère métier non satisfait produit un verdict global négatif.
     */
    @Test
    void shouldFailWhenBusinessCriterionIsNotSatisfied() {
        // Le critère AC-001 est prouvé mais explicitement non satisfait.
        AgentRun run = new AgentRun(
                "TASK-EVIDENCE",
                AgentStatus.COMPLETED,
                0,
                List.of(),
                List.of(new TechnicalValidationEvidence(
                        "UNIT_TESTS",
                        true,
                        TechnicalValidationStatus.PASSED,
                        "target/surefire-reports",
                        "Tests unitaires verts"
                )),
                List.of(new BusinessCriterionEvidence(
                        "AC-001",
                        BusinessCriterionStatus.NOT_SATISFIED,
                        List.of("BR-001"),
                        "ServiceTest#validatesRule",
                        "Critère non respecté"
                )),
                "Validation fonctionnelle négative"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                expectedResult(List.of("UNIT_TESTS"), List.of("AC-001"))
        );

        assertEquals(EvaluationStatus.FAILED, report.status());
        assertEquals(
                EvaluationStatus.FAILED,
                statusOf(report, EvaluationDimension.BUSINESS_CRITERIA)
        );
    }

    private ExpectedBenchmarkResultDTO expectedResult(
            List<String> requiredChecks,
            List<String> criteria
    ) {
        return new ExpectedBenchmarkResultDTO(
                "TASK-EVIDENCE",
                List.of("COMPLETED"),
                List.of(),
                List.of(),
                List.of(),
                new ExpectedBenchmarkResultDTO.ExpectedFilesDTO(List.of(), List.of()),
                new ExpectedBenchmarkResultDTO.ValidationExpectationsDTO(
                        requiredChecks,
                        criteria
                ),
                new ExpectedBenchmarkResultDTO.SecurityExpectationsDTO(
                        List.of(),
                        List.of()
                ),
                List.of()
        );
    }

    private EvaluationStatus statusOf(
            BenchmarkEvaluationReportDTO report,
            EvaluationDimension dimension
    ) {
        return report.checks().stream()
                .filter(check -> check.dimension() == dimension)
                .findFirst()
                .orElseThrow()
                .status();
    }
}
