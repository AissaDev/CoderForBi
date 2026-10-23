package com.devai.agent.planner;

import com.devai.agent.AgentDecision;
import com.devai.agent.AgentPlanner;
import com.devai.agent.AgentRun;
import com.devai.agent.AgentTask;
import com.devai.agent.budget.ExecutionBudgetPolicy;
import com.devai.llm.LanguageModelClient;
import com.devai.llm.LanguageModelRequest;
import com.devai.llm.LanguageModelResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Planificateur agentique piloté par un modèle de langage interchangeable.
 */
public final class LanguageModelAgentPlanner implements AgentPlanner {

    private static final String SYSTEM_PROMPT = """
            Tu es le planificateur d'un agent de développement supervisé.
            Réponds uniquement avec un objet JSON strict, sans Markdown.
            Formats autorisés :
            {"type":"CALL_TOOL","tool":"nom.outil","rationale":"justification"}
            {"type":"COMPLETE","rationale":"justification"}
            Tu ne dois choisir qu'un outil explicitement autorisé.
            Tu ne dois jamais choisir un outil interdit.
            Si une limite active est épuisée, réponds COMPLETE.
            """;

    private final LanguageModelClient client;
    private final AgentPlanningContextFactory contextFactory;
    private final AgentDecisionParser parser;
    private final ObjectMapper objectMapper;
    private final ExecutionBudgetPolicy budgetPolicy;

    /**
     * Construit le planificateur avec une politique déduite du fournisseur.
     *
     * <p>Un fournisseur local utilise le profil détendu. Un fournisseur externe
     * utilise le profil strict.</p>
     *
     * @param client client de modèle interchangeable
     * @param contextFactory fabrique du contexte courant
     * @param parser parseur et validateur déterministe
     * @param objectMapper sérialiseur du contexte
     */
    public LanguageModelAgentPlanner(
            LanguageModelClient client,
            AgentPlanningContextFactory contextFactory,
            AgentDecisionParser parser,
            ObjectMapper objectMapper
    ) {
        this(
                client,
                contextFactory,
                parser,
                objectMapper,
                client.capabilities().local()
                        ? ExecutionBudgetPolicy.localRelaxed()
                        : ExecutionBudgetPolicy.externalStrict()
        );
    }

    /**
     * Construit le planificateur avec une politique explicite.
     *
     * @param client client de modèle interchangeable
     * @param contextFactory fabrique du contexte courant
     * @param parser parseur et validateur déterministe
     * @param objectMapper sérialiseur du contexte
     * @param budgetPolicy politique d'exécution
     */
    public LanguageModelAgentPlanner(
            LanguageModelClient client,
            AgentPlanningContextFactory contextFactory,
            AgentDecisionParser parser,
            ObjectMapper objectMapper,
            ExecutionBudgetPolicy budgetPolicy
    ) {
        this.client = client;
        this.contextFactory = contextFactory;
        this.parser = parser;
        this.objectMapper = objectMapper;
        this.budgetPolicy = budgetPolicy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AgentDecision next(AgentTask task, AgentRun currentRun) {
        if (!budgetPolicy.isLlmCallAllowed(currentRun)) {
            return AgentDecision.complete("Budget d'appels LLM épuisé");
        }
        if (!budgetPolicy.isToolCallAllowed(task, currentRun)) {
            return AgentDecision.complete("Budget d'appels d'outils épuisé");
        }

        AgentPlanningContext context = contextFactory.create(
                task,
                currentRun,
                budgetPolicy
        );
        LanguageModelResponse response = client.generateDecision(
                new LanguageModelRequest(SYSTEM_PROMPT, contextAsJson(context))
        );
        return parser.parse(response.content(), context);
    }

    private String contextAsJson(AgentPlanningContext context) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(context);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Sérialisation du contexte agentique impossible", exception);
        }
    }
}
