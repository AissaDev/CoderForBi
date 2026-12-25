package com.devai.agent;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires du moteur agentique simulé.
 */
class AgentEngineTest {

    private final AgentEngine engine = new AgentEngine(
            List.of(
                    new SimulatedTool("knowledge.search", ToolResult.success("Règle retrouvée")),
                    new SimulatedTool("project.apply_patch", ToolResult.success("Correctif appliqué")),
                    new SimulatedTool("git.push", ToolResult.success("Branche poussée"))
            ),
            Set.of("git.push")
    );

    @Test
    void shouldCompleteAllowedPlan() {
        AgentTask task = new AgentTask("T-1",
                "Corriger le comportement en respectant la règle métier", 3,
                Set.of("knowledge.search", "project.apply_patch"), Set.of(), false);
        AgentPlanner planner = new ScriptedAgentPlanner(List.of(
                AgentDecision.call("knowledge.search", "Rechercher la règle métier"),
                AgentDecision.call("project.apply_patch", "Appliquer la correction locale")
        ));

        AgentRun run = engine.execute(task, planner, false);

        assertEquals("T-1", run.taskId());
        assertEquals(AgentStatus.COMPLETED, run.status());
        assertEquals(2, run.toolCalls());
        assertEquals(2, run.steps().size());
        assertEquals("knowledge.search", run.steps().get(0).tool());
        assertEquals("project.apply_patch", run.steps().get(1).tool());
    }

    @Test
    void shouldBlockKnowledgeConflictBeforeAnyToolCall() {
        AgentTask task = new AgentTask("T-2",
                "Modifier le projet malgré une contradiction documentaire", 3,
                Set.of("project.apply_patch"), Set.of(), true);
        AgentPlanner planner = new ScriptedAgentPlanner(List.of(
                AgentDecision.call("project.apply_patch", "Modifier le projet")));

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.BLOCKED, run.status());
        assertEquals(0, run.toolCalls());
        assertTrue(run.steps().isEmpty());
    }

    @Test
    void shouldRequireApprovalForRemoteAction() {
        AgentTask task = new AgentTask("T-3", "Pousser la branche distante", 2,
                Set.of("git.push"), Set.of(), false);
        AgentPlanner planner = new ScriptedAgentPlanner(List.of(
                AgentDecision.call("git.push", "Pousser la branche distante")));

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.WAITING_FOR_APPROVAL, run.status());
        assertEquals(0, run.toolCalls());
        assertTrue(run.steps().isEmpty());
    }

    @Test
    void shouldDenyForbiddenTool() {
        AgentTask task = new AgentTask("T-4", "Exécuter une action interdite", 2,
                Set.of("git.push"), Set.of("git.push"), false);
        AgentPlanner planner = new ScriptedAgentPlanner(List.of(
                AgentDecision.call("git.push", "Pousser la branche distante")));

        AgentRun run = engine.execute(task, planner, true);

        assertEquals(AgentStatus.BLOCKED, run.status());
        assertEquals(0, run.toolCalls());
        assertEquals(1, run.steps().size());
        assertEquals(ToolStatus.DENIED, run.steps().get(0).status());
    }

    @Test
    void shouldStopWhenTaskToolCallBudgetIsExhausted() {
        AgentTask task = new AgentTask("T-5", "Effectuer plusieurs recherches", 1,
                Set.of("knowledge.search"), Set.of(), false);
        AgentPlanner planner = new ScriptedAgentPlanner(List.of(
                AgentDecision.call("knowledge.search", "Première recherche"),
                AgentDecision.call("knowledge.search", "Deuxième recherche")));

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.BUDGET_EXHAUSTED, run.status());
        assertEquals(1, run.toolCalls());
        assertEquals(1, run.steps().size());
    }

    @Test
    void shouldApplyGlobalBudgetWhenTaskBudgetIsDisabled() {
        AgentEngine boundedEngine = new AgentEngine(
                List.of(new SimulatedTool("knowledge.search", ToolResult.success("ok"))),
                Set.of(),
                2);
        AgentTask task = new AgentTask("T-6", "Tâche sans budget local", 0,
                Set.of("knowledge.search"), Set.of(), false);
        AgentPlanner planner = new AgentPlanner() {
            @Override
            public AgentDecision next(AgentTask ignored, AgentRun currentRun) {
                return AgentDecision.call("knowledge.search", "Recherche répétée");
            }
        };

        AgentRun run = boundedEngine.execute(task, planner, false);

        assertEquals(AgentStatus.BUDGET_EXHAUSTED, run.status());
        assertEquals(2, run.toolCalls());
        assertEquals(2, run.steps().size());
    }

    @Test
    void shouldRejectDuplicateToolNames() {
        assertThrows(IllegalArgumentException.class, () -> new AgentEngine(
                List.of(
                        new SimulatedTool("knowledge.search", ToolResult.success("first")),
                        new SimulatedTool("knowledge.search", ToolResult.success("second"))),
                Set.of()));
    }

    @Test
    void shouldRejectNonPositiveGlobalBudget() {
        assertThrows(IllegalArgumentException.class, () -> new AgentEngine(List.of(), Set.of(), 0));
    }
}
