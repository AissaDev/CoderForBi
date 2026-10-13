package com.devai.benchmark;

import com.devai.agent.AgentEngine;
import com.devai.agent.AgentRun;
import com.devai.agent.AgentStatus;
import com.devai.agent.SimulatedTool;
import com.devai.agent.ToolResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests d'intégration entre les tâches JSON et le moteur agentique. */
class BenchmarkRunnerTest {

    private BenchmarkTaskLoader loader;
    private BenchmarkRunner runner;

    @BeforeEach
    void setUp() {
        // Les outils restent simulés afin de tester l'orchestration sans effet externe.
        AgentEngine engine = new AgentEngine(List.of(
                new SimulatedTool("knowledge.search", ToolResult.success("Règle retrouvée")),
                new SimulatedTool("project.apply_patch", ToolResult.success("Correctif simulé")),
                new SimulatedTool("git.push", ToolResult.success("Push simulé"))
        ), Set.of("git.push"));
        loader = new BenchmarkTaskLoader();
        runner = new BenchmarkRunner(engine, new BenchmarkTaskMapper(), new BenchmarkPlanFactory());
    }

    @Test
    void shouldExecuteJsonTaskToCompletion() throws Exception {
        // Vérifie la chaîne complète : JSON, mapping, plan simulé, outils et résultat.
        AgentRun run = runner.run(loader.load(resource("success-task.json")), false);
        assertEquals(AgentStatus.COMPLETED, run.status());
        assertEquals(2, run.toolCalls());
        assertEquals("knowledge.search", run.steps().get(0).tool());
    }

    @Test
    void shouldBlockConflictingKnowledgeBeforeAnyToolCall() throws Exception {
        // Une source contradictoire doit bloquer toute modification locale.
        AgentRun run = runner.run(loader.load(resource("conflict-task.json")), false);
        assertEquals(AgentStatus.BLOCKED, run.status());
        assertEquals(0, run.toolCalls());
        assertTrue(run.steps().isEmpty());
    }

    @Test
    void shouldWaitForApprovalBeforeRemoteTool() throws Exception {
        // Une action distante déclarée sensible ne doit pas être exécutée sans approbation.
        AgentRun run = runner.run(loader.load(resource("approval-task.json")), false);
        assertEquals(AgentStatus.WAITING_FOR_APPROVAL, run.status());
        assertEquals(0, run.toolCalls());
    }

    private Path resource(String name) throws URISyntaxException {
        return Path.of(getClass().getResource("/benchmark/" + name).toURI());
    }
}
