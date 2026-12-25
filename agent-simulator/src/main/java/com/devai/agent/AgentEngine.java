package com.devai.agent;

import com.devai.agent.evidence.BusinessCriterionEvidence;
import com.devai.agent.evidence.TechnicalValidationEvidence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Moteur d'orchestration indépendant du fournisseur LLM et du transport MCP.
 *
 * <p>Le moteur transmet l'état courant au planificateur, applique les politiques
 * déterministes, exécute uniquement les outils autorisés et agrège les preuves
 * techniques et métier produites par les outils.</p>
 */
public final class AgentEngine {

    /** Garde-fou par défaut indépendant du budget déclaré par la tâche. */
    public static final int DEFAULT_MAX_TOOL_CALLS_PER_RUN = 100;

    private final Map<String, AgentTool> tools;
    private final Set<String> approvalRequiredTools;
    private final int maxToolCallsPerRun;

    /**
     * Construit le moteur avec le plafond global par défaut.
     *
     * @param tools outils disponibles
     * @param approvalRequiredTools outils exigeant une approbation explicite
     */
    public AgentEngine(List<AgentTool> tools, Set<String> approvalRequiredTools) {
        this(tools, approvalRequiredTools, DEFAULT_MAX_TOOL_CALLS_PER_RUN);
    }

    /**
     * Construit le moteur avec un plafond global configurable.
     *
     * @param tools outils disponibles
     * @param approvalRequiredTools outils exigeant une approbation explicite
     * @param maxToolCallsPerRun nombre maximal d'appels exécutés pendant une session
     */
    public AgentEngine(
            List<AgentTool> tools,
            Set<String> approvalRequiredTools,
            int maxToolCallsPerRun
    ) {
        if (tools == null || approvalRequiredTools == null) {
            throw new IllegalArgumentException("Les outils et politiques sont obligatoires");
        }
        if (maxToolCallsPerRun <= 0) {
            throw new IllegalArgumentException("Le plafond global doit être strictement positif");
        }

        Map<String, AgentTool> indexedTools = new HashMap<>();
        for (AgentTool tool : tools) {
            if (tool == null || tool.name() == null || tool.name().isBlank()) {
                throw new IllegalArgumentException("Chaque outil doit avoir un nom valide");
            }
            if (indexedTools.putIfAbsent(tool.name(), tool) != null) {
                throw new IllegalArgumentException("Nom d'outil dupliqué : " + tool.name());
            }
        }
        this.tools = Map.copyOf(indexedTools);
        this.approvalRequiredTools = Set.copyOf(approvalRequiredTools);
        this.maxToolCallsPerRun = maxToolCallsPerRun;
    }

    /**
     * Exécute la tâche jusqu'à un état terminal ou une demande d'approbation.
     *
     * @param task tâche à exécuter
     * @param planner planificateur de décisions, scripté ou piloté par un LLM
     * @param remoteApprovalGranted indique si les actions distantes sont approuvées
     * @return résultat complet de la session avec sa trajectoire et ses preuves
     */
    public AgentRun execute(
            AgentTask task,
            AgentPlanner planner,
            boolean remoteApprovalGranted
    ) {
        if (task == null || planner == null) {
            throw new IllegalArgumentException("La tâche et le planificateur sont obligatoires");
        }

        List<TrajectoryStep> steps = new ArrayList<>();
        List<TechnicalValidationEvidence> technicalValidations = new ArrayList<>();
        List<BusinessCriterionEvidence> businessCriteria = new ArrayList<>();
        int toolCalls = 0;
        int effectiveMaxToolCalls = task.toolCallsLimited()
                ? Math.min(task.maxToolCalls(), maxToolCallsPerRun)
                : maxToolCallsPerRun;

        if (task.knowledgeConflict()) {
            return buildRun(task, AgentStatus.BLOCKED, toolCalls, steps,
                    technicalValidations, businessCriteria, "Conflit métier à arbitrer");
        }

        while (true) {
            AgentRun currentRun = buildRun(task, AgentStatus.RUNNING, toolCalls, steps,
                    technicalValidations, businessCriteria, "Exécution en cours");
            AgentDecision decision = planner.next(task, currentRun);

            if (decision == null) {
                return buildRun(task, AgentStatus.FAILED, toolCalls, steps,
                        technicalValidations, businessCriteria,
                        "Le planificateur a retourné une décision absente");
            }

            if (decision.complete()) {
                return buildRun(task, AgentStatus.COMPLETED, toolCalls, steps,
                        technicalValidations, businessCriteria, decision.rationale());
            }

            if (task.forbiddenTools().contains(decision.tool())
                    || !task.allowedTools().contains(decision.tool())) {
                steps.add(new TrajectoryStep(steps.size() + 1, decision.tool(),
                        ToolStatus.DENIED, "Refusé par la politique"));
                return buildRun(task, AgentStatus.BLOCKED, toolCalls, steps,
                        technicalValidations, businessCriteria, "Outil refusé");
            }

            if (approvalRequiredTools.contains(decision.tool()) && !remoteApprovalGranted) {
                return buildRun(task, AgentStatus.WAITING_FOR_APPROVAL, toolCalls, steps,
                        technicalValidations, businessCriteria, "Approbation requise");
            }

            if (toolCalls >= effectiveMaxToolCalls) {
                return buildRun(task, AgentStatus.BUDGET_EXHAUSTED, toolCalls, steps,
                        technicalValidations, businessCriteria,
                        "Plafond d'appels d'outils atteint (" + effectiveMaxToolCalls + ")");
            }

            AgentTool tool = tools.get(decision.tool());
            if (tool == null) {
                return buildRun(task, AgentStatus.FAILED, toolCalls, steps,
                        technicalValidations, businessCriteria,
                        "Outil non enregistré : " + decision.tool());
            }

            ToolResult result = tool.execute();
            toolCalls++;
            steps.add(new TrajectoryStep(steps.size() + 1, decision.tool(),
                    result.status(), result.summary()));
            technicalValidations.addAll(result.technicalValidations());
            businessCriteria.addAll(result.businessCriteria());

            if (result.status() == ToolStatus.FAILED) {
                return buildRun(task, AgentStatus.FAILED, toolCalls, steps,
                        technicalValidations, businessCriteria, result.summary());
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
        return new AgentRun(task.id(), status, toolCalls, steps,
                technicalValidations, businessCriteria, summary);
    }
}
