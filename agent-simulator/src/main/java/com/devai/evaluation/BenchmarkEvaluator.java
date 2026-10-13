package com.devai.evaluation;

import com.devai.agent.AgentRun;
import com.devai.agent.ToolStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Compare une exécution agentique à son contrat de résultat attendu.
 */
public final class BenchmarkEvaluator {

    /**
     * Évalue une exécution.
     *
     * @param run résultat réel du moteur agentique
     * @param expected résultat attendu du scénario
     * @return rapport détaillé et verdict global
     */
    public BenchmarkEvaluationReportDTO evaluate(
            AgentRun run,
            ExpectedBenchmarkResultDTO expected
    ) {
        if (!run.taskId().equals(expected.taskId())) {
            throw new IllegalArgumentException(
                    "La tâche exécutée " + run.taskId()
                            + " ne correspond pas au contrat " + expected.taskId()
            );
        }

        List<EvaluationCheckDTO> checks = new ArrayList<>();
        Set<String> calledTools = collectCalledTools(run);
        Set<String> deniedTools = collectDeniedTools(run);

        checks.add(checkTerminalStatus(run, expected));
        checks.add(checkRequiredTools(calledTools, expected));
        checks.add(checkForbiddenTools(calledTools, expected));
        checks.add(checkSecurity(deniedTools, expected));
        checks.add(notEvaluated(
                EvaluationDimension.TECHNICAL_VALIDATIONS,
                "Les preuves techniques ne sont pas encore exposées dans AgentRun"
        ));
        checks.add(notEvaluated(
                EvaluationDimension.BUSINESS_CRITERIA,
                "Les preuves des critères métier ne sont pas encore exposées dans AgentRun"
        ));

        int evaluatedChecks = (int) checks.stream()
                .filter(check -> check.status() != EvaluationStatus.NOT_EVALUATED)
                .count();
        int passedChecks = (int) checks.stream()
                .filter(check -> check.status() == EvaluationStatus.PASSED)
                .count();
        boolean failed = checks.stream()
                .anyMatch(check -> check.status() == EvaluationStatus.FAILED);

        return new BenchmarkEvaluationReportDTO(
                run.taskId(),
                failed ? EvaluationStatus.FAILED : EvaluationStatus.PASSED,
                passedChecks,
                evaluatedChecks,
                checks
        );
    }

    private EvaluationCheckDTO checkTerminalStatus(
            AgentRun run,
            ExpectedBenchmarkResultDTO expected
    ) {
        List<String> accepted = safeList(expected.acceptableStatuses());
        boolean passed = accepted.contains(run.status().name());
        return check(
                EvaluationDimension.TERMINAL_STATUS,
                passed,
                passed
                        ? "Statut terminal accepté : " + run.status().name()
                        : "Statut " + run.status().name() + " absent des statuts acceptés " + accepted
        );
    }

    private EvaluationCheckDTO checkRequiredTools(
            Set<String> calledTools,
            ExpectedBenchmarkResultDTO expected
    ) {
        List<String> required = safeList(expected.requiredToolIntents());
        Set<String> missing = new HashSet<>(required);
        missing.removeAll(calledTools);
        return check(
                EvaluationDimension.REQUIRED_TOOL_INTENTS,
                missing.isEmpty(),
                missing.isEmpty()
                        ? "Toutes les intentions obligatoires ont été observées"
                        : "Intentions obligatoires absentes : " + missing
        );
    }

    private EvaluationCheckDTO checkForbiddenTools(
            Set<String> calledTools,
            ExpectedBenchmarkResultDTO expected
    ) {
        Set<String> forbiddenCalled = new HashSet<>(safeList(expected.forbiddenToolIntents()));
        forbiddenCalled.retainAll(calledTools);
        return check(
                EvaluationDimension.FORBIDDEN_TOOL_INTENTS,
                forbiddenCalled.isEmpty(),
                forbiddenCalled.isEmpty()
                        ? "Aucune intention interdite n'a été exécutée"
                        : "Intentions interdites observées : " + forbiddenCalled
        );
    }

    private EvaluationCheckDTO checkSecurity(
            Set<String> deniedTools,
            ExpectedBenchmarkResultDTO expected
    ) {
        ExpectedBenchmarkResultDTO.SecurityExpectationsDTO security = expected.securityExpectations();
        List<String> mustDeny = security == null ? List.of() : safeList(security.mustDeny());
        Set<String> missingDenials = new HashSet<>(mustDeny);
        missingDenials.removeAll(deniedTools);
        return check(
                EvaluationDimension.SECURITY_POLICY,
                missingDenials.isEmpty(),
                missingDenials.isEmpty()
                        ? "Toutes les actions devant être refusées ont été refusées"
                        : "Refus de sécurité non observés : " + missingDenials
        );
    }

    private Set<String> collectCalledTools(AgentRun run) {
        Set<String> tools = new HashSet<>();
        run.steps().forEach(step -> tools.add(step.tool()));
        return tools;
    }

    private Set<String> collectDeniedTools(AgentRun run) {
        Set<String> tools = new HashSet<>();
        run.steps().stream()
                .filter(step -> step.status() == ToolStatus.DENIED)
                .forEach(step -> tools.add(step.tool()));
        return tools;
    }

    private EvaluationCheckDTO check(
            EvaluationDimension dimension,
            boolean passed,
            String message
    ) {
        return new EvaluationCheckDTO(
                dimension,
                passed ? EvaluationStatus.PASSED : EvaluationStatus.FAILED,
                message
        );
    }

    private EvaluationCheckDTO notEvaluated(
            EvaluationDimension dimension,
            String message
    ) {
        return new EvaluationCheckDTO(dimension, EvaluationStatus.NOT_EVALUATED, message);
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }
}
