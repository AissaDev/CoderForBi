# DEVAI-008 - Premier planificateur LLM réel avec Ollama

## Objectif

Remplacer progressivement le planificateur scripté par un planificateur piloté par un LLM local, sans permettre au modèle d'exécuter directement un outil.

## Architecture

```text
AgentTask + AgentRun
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

## Sécurité

- le LLM ne peut choisir qu'un outil autorisé ;
- les outils interdits sont rejetés ;
- un JSON invalide est rejeté ;
- un outil inventé est rejeté ;
- le budget restant est vérifié avant l'appel ;
- `AgentEngine` conserve le contrôle final des politiques et approbations ;
- aucun serveur Ollama n'est requis pour les tests Maven ou la CI.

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
