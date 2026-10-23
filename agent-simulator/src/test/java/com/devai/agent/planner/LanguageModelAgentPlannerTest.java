package com.devai.agent.planner;

import com.devai.agent.AgentDecision;
import com.devai.agent.AgentRun;
import com.devai.agent.AgentStatus;
import com.devai.agent.AgentTask;
import com.devai.agent.budget.ExecutionBudgetPolicy;
import com.devai.llm.LanguageModelCapabilities;
import com.devai.llm.LanguageModelClient;
import com.devai.llm.LanguageModelRequest;
import com.devai.llm.LanguageModelResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du planificateur indépendant du fournisseur LLM.
 */
class LanguageModelAgentPlannerTest {

    @Test
    void shouldBuildContextAndReturnValidatedDecision() {
        // Le faux client capture le contexte et renvoie un outil autorisé.
        AtomicReference<LanguageModelRequest> captured = new AtomicReference<>();
        LanguageModelClient fakeClient = new LanguageModelClient() {
            @Override
            public LanguageModelResponse generateDecision(LanguageModelRequest request) {
                captured.set(request);
                return new LanguageModelResponse(
                        "{\"type\":\"CALL_TOOL\",\"tool\":\"knowledge.search\",\"rationale\":\"Chercher la règle\"}",
                        "fake"
                );
            }

            @Override
            public LanguageModelCapabilities capabilities() {
                return new LanguageModelCapabilities("fake", "fake", true, true);
            }
        };
        ObjectMapper mapper = new ObjectMapper();
        LanguageModelAgentPlanner planner = new LanguageModelAgentPlanner(
                fakeClient,
                new AgentPlanningContextFactory(),
                new AgentDecisionParser(mapper),
                mapper
        );
        AgentTask task = new AgentTask(
                "TASK-1",
                "Corriger le service",
                3,
                Set.of("knowledge.search"),
                Set.of("git.push"),
                false
        );
        AgentRun run = new AgentRun(
                "TASK-1",
                AgentStatus.RUNNING,
                1,
                List.of(),
                "En cours"
        );

        AgentDecision decision = planner.next(task, run);

        assertEquals("knowledge.search", decision.tool());
        assertTrue(captured.get().userPrompt().contains("Corriger le service"));
        assertTrue(captured.get().userPrompt().contains("remainingToolCalls"));
    }

    @Test
    void shouldCompleteWithoutCallingModelWhenBudgetIsExhausted() {
        // Le LLM ne doit pas être appelé lorsque le moteur a consommé tout le budget.
        LanguageModelClient forbiddenClient = new LanguageModelClient() {
            @Override
            public LanguageModelResponse generateDecision(LanguageModelRequest request) {
                throw new AssertionError("Le client LLM ne devait pas être appelé");
            }

            @Override
            public LanguageModelCapabilities capabilities() {
                return new LanguageModelCapabilities("fake", "fake", true, true);
            }
        };
        ObjectMapper mapper = new ObjectMapper();
        LanguageModelAgentPlanner planner = new LanguageModelAgentPlanner(
                forbiddenClient,
                new AgentPlanningContextFactory(),
                new AgentDecisionParser(mapper),
                mapper,
                ExecutionBudgetPolicy.externalStrict()
        );
        AgentTask task = new AgentTask(
                "TASK-2",
                "Tâche bornée",
                1,
                Set.of("knowledge.search"),
                Set.of(),
                false
        );
        AgentRun run = new AgentRun(
                "TASK-2",
                AgentStatus.RUNNING,
                1,
                List.of(),
                "Budget consommé"
        );

        AgentDecision decision = planner.next(task, run);

        assertTrue(decision.complete());
    }
}
