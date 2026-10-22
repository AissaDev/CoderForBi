package com.devai.agent;

import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.TechnicalValidationEvidence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Moteur d'orchestration indépendant du LLM et du transport MCP.
 */
public final class AgentEngine {

    private final Map<String, AgentTool> tools;
    private final Set<String> approvalRequiredTools;

    /**
     * Construit le moteur avec les outils et les actions soumises à approbation.
     *
     * @param tools outils disponibles
     * @param approvalRequiredTools outils exigeant une approbation
     */
    public AgentEngine(List<AgentTool> tools, Set<String> approvalRequiredTools) {
        Map<String, AgentTool> indexed = new HashMap<>();
        for (AgentTool tool : tools) {
            indexed.put(tool.name(), tool);
        }
        this.tools = Map.copyOf(indexed);
        this.approvalRequiredTools = Set.copyOf(approvalRequiredTools);
    }

    /**
     * Exécute le plan jusqu'à un état terminal et agrège les preuves des outils.
     *
     * @param task tâche à exécuter
     * @param planner planificateur de décisions
     * @param remoteApprovalGranted indique si les actions distantes sont approuvées
     * @return résultat complet de la session
     */
    public AgentRun execute(
            AgentTask task,
            AgentPlanner planner,
            boolean remoteApprovalGranted
    ) {
        List<TrajectoryStep> steps = new ArrayList<>();
        List<TechnicalValidationEvidence> technicalValidations = new ArrayList<>();
        List<BusinessCriterionEvidence> businessCriteria = new ArrayList<>();
        int toolCalls = 0;

        if (task.knowledgeConflict()) {
            return buildRun(
                    task,
                    AgentStatus.BLOCKED,
                    toolCalls,
                    steps,
                    technicalValidations,
                    businessCriteria,
                    "Conflit métier à arbitrer"
            );
        }

        while (true) {
            AgentDecision decision = planner.next(steps.size());
            if (decision.complete()) {
                return buildRun(
                        task,
                        AgentStatus.COMPLETED,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        decision.rationale()
                );
            }
            if (toolCalls >= task.maxToolCalls()) {
                return buildRun(
                        task,
                        AgentStatus.BUDGET_EXHAUSTED,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        "Budget épuisé"
                );
            }
            if (task.forbiddenTools().contains(decision.tool())
                    || !task.allowedTools().contains(decision.tool())) {
                steps.add(new TrajectoryStep(
                        steps.size() + 1,
                        decision.tool(),
                        ToolStatus.DENIED,
                        "Refusé par la politique"
                ));
                return buildRun(
                        task,
                        AgentStatus.BLOCKED,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        "Outil refusé"
                );
            }
            if (approvalRequiredTools.contains(decision.tool()) && !remoteApprovalGranted) {
                return buildRun(
                        task,
                        AgentStatus.WAITING_FOR_APPROVAL,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        "Approbation requise"
                );
            }

            AgentTool tool = tools.get(decision.tool());
            if (tool == null) {
                return buildRun(
                        task,
                        AgentStatus.FAILED,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        "Outil non enregistré : " + decision.tool()
                );
            }

            ToolResult result = tool.execute();
            toolCalls++;
            steps.add(new TrajectoryStep(
                    steps.size() + 1,
                    decision.tool(),
                    result.status(),
                    result.summary()
            ));
            technicalValidations.addAll(result.technicalValidations());
            businessCriteria.addAll(result.businessCriteria());

            if (result.status() == ToolStatus.FAILED) {
                return buildRun(
                        task,
                        AgentStatus.FAILED,
                        toolCalls,
                        steps,
                        technicalValidations,
                        businessCriteria,
                        result.summary()
                );
            }
        }
    }

    private AgentRun buildRun(
            AgentTask task,
            AgentStatus status,
            int toolCalls,
            List<TrajectoryStep> steps,
            List<TechnicalValidationEvidence> technicalValidations,
            List<BusinessCriterionEvidence> businessCriteria,
            String summary
    ) {
        return new AgentRun(
                task.id(),
                status,
                toolCalls,
                steps,
                technicalValidations,
                businessCriteria,
                summary
        );
    }
}
