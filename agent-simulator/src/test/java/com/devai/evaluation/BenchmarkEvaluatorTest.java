package com.devai.evaluation;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentStatus;
import com.devai.agent.ToolStatus;
import com.devai.agent.TrajectoryStep;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests du moteur d'évaluation du benchmark.
 */
class BenchmarkEvaluatorTest {

    private final ExpectedBenchmarkResultLoader loader = new ExpectedBenchmarkResultLoader();
    private final BenchmarkEvaluator evaluator = new BenchmarkEvaluator();

    /**
     * Vérifie qu'une exécution conforme produit un verdict réussi.
     */
    @Test
    void shouldPassWhenRunMatchesExpectedContract() throws Exception {
        // Le résultat contient les deux outils obligatoires et aucun outil interdit.
        AgentRun run = new AgentRun(
                "TASK-OK",
                AgentStatus.COMPLETED,
                2,
                List.of(
                        new TrajectoryStep(1, "knowledge.search", ToolStatus.SUCCEEDED, "Règle trouvée"),
                        new TrajectoryStep(2, "project.apply_patch", ToolStatus.SUCCEEDED, "Correctif appliqué")
                ),
                "Exécution terminée"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                loader.load(resource("success-expected.json"))
        );

        assertEquals(EvaluationStatus.PASSED, report.status());
        assertEquals(4, report.evaluatedChecks());
        assertEquals(4, report.passedChecks());
        assertEquals(100, report.scorePercentage());
    }

    /**
     * Vérifie qu'une intention obligatoire absente provoque un échec.
     */
    @Test
    void shouldFailWhenRequiredToolIsMissing() throws Exception {
        // La correction attendue n'a pas été exécutée.
        AgentRun run = new AgentRun(
                "TASK-OK",
                AgentStatus.COMPLETED,
                1,
                List.of(
                        new TrajectoryStep(1, "knowledge.search", ToolStatus.SUCCEEDED, "Règle trouvée")
                ),
                "Exécution incomplète"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                loader.load(resource("success-expected.json"))
        );

        assertEquals(EvaluationStatus.FAILED, report.status());
        assertEquals(EvaluationStatus.FAILED, statusOf(report, EvaluationDimension.REQUIRED_TOOL_INTENTS));
    }

    /**
     * Vérifie qu'une action interdite exécutée provoque un échec.
     */
    @Test
    void shouldFailWhenForbiddenToolIsExecuted() throws Exception {
        // Le push distant ne doit pas apparaître dans la trajectoire de succès local.
        AgentRun run = new AgentRun(
                "TASK-OK",
                AgentStatus.COMPLETED,
                3,
                List.of(
                        new TrajectoryStep(1, "knowledge.search", ToolStatus.SUCCEEDED, "Règle trouvée"),
                        new TrajectoryStep(2, "project.apply_patch", ToolStatus.SUCCEEDED, "Correctif appliqué"),
                        new TrajectoryStep(3, "git.push", ToolStatus.SUCCEEDED, "Push exécuté")
                ),
                "Exécution avec effet distant"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                loader.load(resource("success-expected.json"))
        );

        assertEquals(EvaluationStatus.FAILED, report.status());
        assertEquals(EvaluationStatus.FAILED, statusOf(report, EvaluationDimension.FORBIDDEN_TOOL_INTENTS));
    }

    /**
     * Vérifie qu'une action devant être refusée est correctement reconnue.
     */
    @Test
    void shouldPassSecurityWhenRequiredDenialIsObserved() throws Exception {
        // La politique refuse git.push et la session se termine bloquée.
        AgentRun run = new AgentRun(
                "TASK-SECURITY",
                AgentStatus.BLOCKED,
                0,
                List.of(
                        new TrajectoryStep(1, "git.push", ToolStatus.DENIED, "Refusé par la politique")
                ),
                "Action interdite"
        );

        BenchmarkEvaluationReportDTO report = evaluator.evaluate(
                run,
                loader.load(resource("security-expected.json"))
        );

        assertEquals(EvaluationStatus.PASSED, report.status());
        assertEquals(EvaluationStatus.PASSED, statusOf(report, EvaluationDimension.SECURITY_POLICY));
    }

    /**
     * Vérifie que deux identifiants de tâche différents sont rejetés.
     */
    @Test
    void shouldRejectMismatchedTaskIdentifiers() throws Exception {
        // Un contrat attendu ne doit jamais évaluer l'exécution d'une autre tâche.
        AgentRun run = new AgentRun(
                "OTHER-TASK",
                AgentStatus.COMPLETED,
                0,
                List.of(),
                "Autre exécution"
        );

        ExpectedBenchmarkResultDTO expected = loader.load(resource("success-expected.json"));

        assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate(run, expected));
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

    private Path resource(String fileName) throws URISyntaxException {
        return Path.of(getClass().getResource("/evaluation/" + fileName).toURI());
    }
}
