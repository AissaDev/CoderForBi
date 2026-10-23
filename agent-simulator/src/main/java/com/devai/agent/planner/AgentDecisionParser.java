package com.devai.agent.planner;

import com.devai.agent.AgentDecision;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Transforme une réponse JSON LLM en décision agentique validée.
 */
public final class AgentDecisionParser {

    private final ObjectMapper objectMapper;

    /**
     * Construit le parseur JSON.
     *
     * @param objectMapper parseur Jackson
     */
    public AgentDecisionParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Parse et valide une réponse du modèle.
     *
     * @param content JSON brut
     * @param context contexte utilisé pour la validation
     * @return décision agentique sûre
     */
    public AgentDecision parse(String content, AgentPlanningContext context) {
        try {
            JsonNode root = objectMapper.readTree(content);
            String type = requiredText(root, "type");
            String rationale = requiredText(root, "rationale");

            return switch (type) {
                case "CALL_TOOL" -> parseToolCall(root, rationale, context);
                case "COMPLETE" -> AgentDecision.complete(rationale);
                default -> throw new IllegalArgumentException(
                        "Type de décision LLM inconnu : " + type
                );
            };
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Réponse LLM JSON invalide", exception);
        }
    }

    private AgentDecision parseToolCall(
            JsonNode root,
            String rationale,
            AgentPlanningContext context
    ) {
        if (context.toolCallsLimited()
                && context.remainingToolCalls() != null
                && context.remainingToolCalls() <= 0) {
            throw new IllegalArgumentException("Le budget d'appels d'outils est épuisé");
        }
        String tool = requiredText(root, "tool");
        if (!context.allowedTools().contains(tool)) {
            throw new IllegalArgumentException("Outil non autorisé proposé par le LLM : " + tool);
        }
        if (context.forbiddenTools().contains(tool)) {
            throw new IllegalArgumentException("Outil interdit proposé par le LLM : " + tool);
        }
        return AgentDecision.call(tool, rationale);
    }

    private String requiredText(JsonNode root, String field) {
        JsonNode value = root.path(field);
        if (!value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException("Champ LLM obligatoire absent : " + field);
        }
        return value.asText();
    }
}
