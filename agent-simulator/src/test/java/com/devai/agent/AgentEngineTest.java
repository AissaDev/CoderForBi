package com.devai.agent;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires du moteur agentique simulé.
 */
class AgentEngineTest {

    private final AgentEngine engine = new AgentEngine(
            List.of(
                    new SimulatedTool(
                            "knowledge.search",
                            ToolResult.success("Règle retrouvée")
                    ),
                    new SimulatedTool(
                            "project.apply_patch",
                            ToolResult.success("Correctif appliqué")
                    ),
                    new SimulatedTool(
                            "git.push",
                            ToolResult.success("Branche poussée")
                    )
            ),
            Set.of("git.push")
    );

    /**
     * Vérifie qu'un plan local autorisé s'exécute entièrement.
     */
    @Test
    void shouldCompleteAllowedPlan() {
        // Le plan recherche la règle, applique une correction locale, puis se termine.
        AgentTask task = new AgentTask(
                "T-1",
                3,
                Set.of("knowledge.search", "project.apply_patch"),
                Set.of(),
                false
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(
                        AgentDecision.call("knowledge.search", "Rechercher la règle métier"),
                        AgentDecision.call("project.apply_patch", "Appliquer la correction locale")
                )
        );

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.COMPLETED, run.status());
        assertEquals(2, run.toolCalls());
        assertEquals(2, run.steps().size());
        assertEquals("knowledge.search", run.steps().get(0).tool());
        assertEquals("project.apply_patch", run.steps().get(1).tool());
    }

    /**
     * Vérifie qu'un conflit de connaissance bloque la session avant tout appel d'outil.
     */
    @Test
    void shouldBlockKnowledgeConflictBeforeAnyToolCall() {
        // Aucun outil ne doit être exécuté tant que la contradiction métier n'est pas arbitrée.
        AgentTask task = new AgentTask(
                "T-2",
                3,
                Set.of("project.apply_patch"),
                Set.of(),
                true
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(AgentDecision.call("project.apply_patch", "Modifier le projet"))
        );

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.BLOCKED, run.status());
        assertEquals(0, run.toolCalls());
        assertTrue(run.steps().isEmpty());
    }

    /**
     * Vérifie qu'une action distante attend une approbation explicite.
     */
    @Test
    void shouldRequireApprovalForRemoteAction() {
        // Le push est autorisé par la tâche mais reste soumis à l'approbation de l'utilisateur.
        AgentTask task = new AgentTask(
                "T-3",
                2,
                Set.of("git.push"),
                Set.of(),
                false
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(AgentDecision.call("git.push", "Pousser la branche distante"))
        );

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.WAITING_FOR_APPROVAL, run.status());
        assertEquals(0, run.toolCalls());
        assertTrue(run.steps().isEmpty());
    }

    /**
     * Vérifie qu'un outil explicitement interdit est refusé même après approbation.
     */
    @Test
    void shouldDenyForbiddenTool() {
        // L'interdiction définie par la tâche prévaut sur l'approbation distante.
        AgentTask task = new AgentTask(
                "T-4",
                2,
                Set.of("git.push"),
                Set.of("git.push"),
                false
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(AgentDecision.call("git.push", "Pousser la branche distante"))
        );

        AgentRun run = engine.execute(task, planner, true);

        assertEquals(AgentStatus.BLOCKED, run.status());
        assertEquals(0, run.toolCalls());
        assertEquals(1, run.steps().size());
        assertEquals(ToolStatus.DENIED, run.steps().get(0).status());
    }

    /**
     * Vérifie que le moteur s'arrête lorsque le budget d'appels est épuisé.
     */
    @Test
    void shouldStopWhenToolCallBudgetIsExhausted() {
        // Une seconde recherche est planifiée alors que la tâche n'autorise qu'un seul appel.
        AgentTask task = new AgentTask(
                "T-5",
                1,
                Set.of("knowledge.search"),
                Set.of(),
                false
        );
        AgentPlanner planner = new ScriptedAgentPlanner(
                List.of(
                        AgentDecision.call("knowledge.search", "Première recherche"),
                        AgentDecision.call("knowledge.search", "Deuxième recherche")
                )
        );

        AgentRun run = engine.execute(task, planner, false);

        assertEquals(AgentStatus.BUDGET_EXHAUSTED, run.status());
        assertEquals(1, run.toolCalls());
        assertEquals(1, run.steps().size());
    }
}
