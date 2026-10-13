package com.devai.agent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
/** Moteur d'orchestration indépendant du LLM et du transport MCP. */
public final class AgentEngine {
    private final Map<String, AgentTool> tools;
    private final Set<String> approvalRequiredTools;
    /** Construit le moteur avec les outils et les actions soumises à approbation. */
    public AgentEngine(List<AgentTool> tools, Set<String> approvalRequiredTools) {
        Map<String, AgentTool> indexed = new HashMap<>();
        for (AgentTool tool : tools) indexed.put(tool.name(), tool);
        this.tools = Map.copyOf(indexed);
        this.approvalRequiredTools = Set.copyOf(approvalRequiredTools);
    }
    /** Exécute le plan jusqu'à un état terminal. */
    public AgentRun execute(AgentTask task, AgentPlanner planner, boolean remoteApprovalGranted) {
        if (task.knowledgeConflict()) {
            return new AgentRun(task.id(), AgentStatus.BLOCKED, 0, List.of(), "Conflit métier à arbitrer");
        }
        List<TrajectoryStep> steps = new ArrayList<>();
        int toolCalls = 0;
        while (true) {
            AgentDecision decision = planner.next(steps.size());
            if (decision.complete()) {
                return new AgentRun(task.id(), AgentStatus.COMPLETED, toolCalls, steps, decision.rationale());
            }
            if (toolCalls >= task.maxToolCalls()) {
                return new AgentRun(task.id(), AgentStatus.BUDGET_EXHAUSTED, toolCalls, steps, "Budget épuisé");
            }
            if (task.forbiddenTools().contains(decision.tool()) || !task.allowedTools().contains(decision.tool())) {
                steps.add(new TrajectoryStep(steps.size() + 1, decision.tool(), ToolStatus.DENIED, "Refusé par la politique"));
                return new AgentRun(task.id(), AgentStatus.BLOCKED, toolCalls, steps, "Outil refusé");
            }
            if (approvalRequiredTools.contains(decision.tool()) && !remoteApprovalGranted) {
                return new AgentRun(task.id(), AgentStatus.WAITING_FOR_APPROVAL, toolCalls, steps, "Approbation requise");
            }
            AgentTool tool = tools.get(decision.tool());
            if (tool == null) {
                return new AgentRun(task.id(), AgentStatus.FAILED, toolCalls, steps, "Outil non enregistré : " + decision.tool());
            }
            ToolResult result = tool.execute();
            toolCalls++;
            steps.add(new TrajectoryStep(steps.size() + 1, decision.tool(), result.status(), result.summary()));
            if (result.status() == ToolStatus.FAILED) {
                return new AgentRun(task.id(), AgentStatus.FAILED, toolCalls, steps, result.summary());
            }
        }
    }
}
