# DEVAI-008 - Premier planificateur LLM réel avec Ollama

## Objectif

Remplacer progressivement le planificateur scripté par un planificateur piloté par un LLM local, sans permettre au modèle d'exécuter directement un outil.

## Architecture

```text
AgentTask + AgentRun
        ↓
ExecutionBudgetPolicy
        ↓
AgentPlanningContextFactory
        ↓
LanguageModelAgentPlanner
        ↓
LanguageModelClient
        ↓
OllamaLanguageModelClient
        ↓
JSON structuré
        ↓
AgentDecisionParser
        ↓ validation déterministe
AgentDecision
        ↓
AgentEngine
```

## Profils de budget

### LOCAL_RELAXED

- aucune limite financière ;
- appels LLM et outils non limités par défaut ;
- protections contre les boucles et échecs répétitifs toujours actives ;
- arrêt manuel et politiques d'approbation conservés.

### EXTERNAL_STRICT

- appels LLM limités ;
- appels d'outils limités ;
- protection contre les boucles ;
- adapté aux fournisseurs payants ou soumis à quota.

### CUSTOM

- politique configurable par l'utilisateur et le plugin.

## Sécurité

- le LLM ne peut choisir qu'un outil autorisé ;
- les outils interdits sont rejetés ;
- un JSON invalide est rejeté ;
- un outil inventé est rejeté ;
- une limite active est vérifiée avant l'appel ;
- une limite désactivée n'empêche pas les protections de sûreté ;
- `AgentEngine` conserve le contrôle final des politiques et approbations ;
- aucun serveur Ollama n'est requis pour les tests Maven ou la CI.

## Convention de tâche

```text
maxToolCalls > 0  → limite de tâche active
maxToolCalls = 0  → limite numérique désactivée
```

## Configuration locale proposée

```text
URL : http://localhost:11434
Modèle : qwen3:4b-instruct
Endpoint : /api/chat
```

## Validation

```bash
./mvnw -f agent-simulator/pom.xml clean verify
```
