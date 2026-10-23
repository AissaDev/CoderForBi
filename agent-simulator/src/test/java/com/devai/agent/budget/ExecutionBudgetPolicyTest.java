package com.devai.agent.budget;

import com.devai.agent.AgentRun;
import com.devai.agent.AgentStatus;
import com.devai.agent.AgentTask;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des profils de budget local et externe.
 */
class ExecutionBudgetPolicyTest {

    @Test
    void shouldKeepLocalCallsUnlimitedWhileLoopProtectionStaysEnabled() {
        // Le profil local ne limite pas les appels mais conserve la protection de sûreté.
        ExecutionBudgetPolicy policy = ExecutionBudgetPolicy.localRelaxed();
        AgentTask task = task(0);
        AgentRun run = run(500);

        assertTrue(policy.isLlmCallAllowed(run));
        assertTrue(policy.isToolCallAllowed(task, run));
        assertNull(policy.remainingToolCalls(task, run));
        assertTrue(policy.loopProtectionEnabled());
    }

    @Test
    void shouldApplyStrictLimitsForExternalProvider() {
        // Le profil externe bloque les nouveaux outils lorsque la limite de tâche est atteinte.
        ExecutionBudgetPolicy policy = ExecutionBudgetPolicy.externalStrict();
        AgentTask task = task(2);
        AgentRun run = run(2);

        assertFalse(policy.isToolCallAllowed(task, run));
        assertTrue(policy.loopProtectionEnabled());
    }

    private AgentTask task(int maximumCalls) {
        return new AgentTask(
                "TASK-BUDGET",
                "Tester le budget",
                maximumCalls,
                Set.of("knowledge.search"),
                Set.of(),
                false
        );
    }

    private AgentRun run(int calls) {
        return new AgentRun(
                "TASK-BUDGET",
                AgentStatus.RUNNING,
                calls,
                List.of(),
                "En cours"
        );
    }
}
