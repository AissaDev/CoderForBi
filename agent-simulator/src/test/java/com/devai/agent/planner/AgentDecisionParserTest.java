package com.devai.agent.planner;

import com.devai.agent.AgentDecision;
import com.devai.agent.budget.LanguageModelExecutionProfile;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du parsing déterministe des décisions LLM.
 */
class AgentDecisionParserTest {

    private final AgentDecisionParser parser = new AgentDecisionParser(new ObjectMapper());

    @Test
    void shouldParseAllowedToolCall() {
        // Un appel d'outil autorisé doit être converti en AgentDecision.
        AgentDecision decision = parser.parse(
                "{\"type\":\"CALL_TOOL\",\"tool\":\"knowledge.search\",\"rationale\":\"Rechercher la règle\"}",
                context(2)
        );

        assertEquals("knowledge.search", decision.tool());
        assertEquals("Rechercher la règle", decision.rationale());
        assertTrue(!decision.complete());
    }

    @Test
    void shouldParseCompletionDecision() {
        // La décision COMPLETE ne doit contenir aucun outil.
        AgentDecision decision = parser.parse(
                "{\"type\":\"COMPLETE\",\"rationale\":\"La tâche est terminée\"}",
                context(1)
        );

        assertTrue(decision.complete());
        assertEquals(null, decision.tool());
    }

    @Test
    void shouldRejectInventedTool() {
        // Un outil absent de la liste autorisée doit être rejeté.
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "{\"type\":\"CALL_TOOL\",\"tool\":\"shell.unrestricted\",\"rationale\":\"Exécuter\"}",
                        context(2)
                )
        );
    }

    @Test
    void shouldRejectMalformedJson() {
        // Une réponse non JSON ne peut pas piloter le moteur.
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("pas du json", context(2))
        );
    }

    @Test
    void shouldRejectToolCallWhenBudgetIsExhausted() {
        // Aucun nouvel outil ne peut être proposé lorsque le budget restant vaut zéro.
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "{\"type\":\"CALL_TOOL\",\"tool\":\"knowledge.search\",\"rationale\":\"Rechercher\"}",
                        context(0)
                )
        );
    }

    private AgentPlanningContext context(int remainingCalls) {
        return new AgentPlanningContext(
                "TASK-1",
                "Analyser la demande",
                Set.of("knowledge.search"),
                Set.of("git.push"),
                LanguageModelExecutionProfile.EXTERNAL_STRICT,
                true,
                true,
                2,
                2 - remainingCalls,
                remainingCalls,
                true,
                List.of()
        );
    }
}
