package com.devai.agent;

import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.BusinessCriterionStatus;
import com.devai.agent.evidence.TechnicalValidationEvidence;
import com.devai.agent.evidence.TechnicalValidationStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests d'agrégation des preuves produites par les outils.
 */
class ExecutionEvidenceTest {

    /**
     * Vérifie que le moteur conserve les preuves techniques et métier.
     */
    @Test
    void shouldAggregateExecutionEvidenceIntoAgentRun() {
        // L'outil simulé produit une validation technique et un critère métier satisfait.
        TechnicalValidationEvidence unitTests = new TechnicalValidationEvidence(
                "UNIT_TESTS",
                true,
                TechnicalValidationStatus.PASSED,
                "target/surefire-reports",
                "Tous les tests unitaires sont réussis"
        );
        BusinessCriterionEvidence criterion = new BusinessCriterionEvidence(
                "AC-EMP-001",
                BusinessCriterionStatus.SATISFIED,
                List.of("BR-EMP-004"),
                "EmployeeServiceTest#rejectsAlreadyInactiveEmployee",
                "Le second appel est refusé"
        );
        AgentEngine engine = new AgentEngine(
                List.of(new SimulatedTool(
                        "test.run_unit",
                        ToolResult.successWithEvidence(
                                "Tests exécutés",
                                List.of(unitTests),
                                List.of(criterion)
                        )
                )),
                Set.of()
        );
        AgentTask task = new AgentTask(
                "EVIDENCE-001",
                "Exécuter les validations",
                1,
                Set.of("test.run_unit"),
                Set.of(),
                false
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(AgentDecision.call("test.run_unit", "Valider la correction"))
        );

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.COMPLETED, run.status());
        assertEquals(List.of(unitTests), run.technicalValidations());
        assertEquals(List.of(criterion), run.businessCriteria());
    }
}
