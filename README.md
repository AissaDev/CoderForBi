# CoderForBI

> L'agent de développement autonome qui comprend votre métier.

CoderForBI analyse, code, teste et prépare la livraison de modifications logicielles en utilisant une connaissance métier et technique gouvernée.

## Modules actuels

```text
agent-simulator          moteur agentique et planificateur Ollama
knowledge-base           source de vérité documentaire
knowledge-ingestion      parsing structurel des sources
knowledge-projection     projections lexicales, vectorielles et symboliques
tools/dataset-validator  validation du dataset agentique
```

## Règle fondamentale

Le référentiel documentaire reste la source de vérité. Toutes les projections de recherche sont supprimables et reconstruisibles.

## Builds

```bash
./mvnw -f tools/dataset-validator/pom.xml clean verify
./mvnw -f agent-simulator/pom.xml clean verify
./mvnw -f knowledge-base/pom.xml clean verify
./mvnw -f knowledge-ingestion/pom.xml clean verify
./mvnw -f knowledge-projection/pom.xml clean verify
```
