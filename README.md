# CoderForBI

> L'agent de développement autonome qui comprend votre métier.

CoderForBI analyse, code, teste et prépare la livraison de modifications logicielles en utilisant la connaissance métier et technique gouvernée du projet.

## Modules actuels

```text
agent-simulator          moteur agentique, benchmark et planificateur Ollama
knowledge-base           référentiel documentaire gouverné
knowledge-ingestion      parsing structurel des sources de connaissance
tools/dataset-validator  validation du dataset agentique
```

## Principes

- fonction principale : coder, modifier, tester et livrer ;
- LLM local via Ollama sans compte ni crédit ;
- orchestration agentique contrôlée ;
- référentiel documentaire comme source de vérité ;
- index RAG futurs reconstruisibles ;
- preuves, provenance et approbations pour les actions sensibles.

## Builds

```bash
./mvnw -f tools/dataset-validator/pom.xml clean verify
./mvnw -f agent-simulator/pom.xml clean verify
./mvnw -f knowledge-base/pom.xml clean verify
./mvnw -f knowledge-ingestion/pom.xml clean verify
```
