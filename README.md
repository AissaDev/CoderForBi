# CoderForBI

> L'agent de développement autonome qui comprend votre métier.

CoderForBI est un agent de développement local-first et supervisé conçu pour analyser, coder, tester et préparer la livraison de modifications logicielles en s'appuyant sur la connaissance métier et technique réelle du projet.

## Différenciation

- LLM local via Ollama sans compte ni crédit ;
- fournisseurs de modèles interchangeables ;
- orchestration agentique contrôlée ;
- base de connaissances gouvernée et versionnée ;
- RAG métier, technique et fondé sur des preuves ;
- validation par build, tests unitaires, intégration et TNR ;
- approbation des actions sensibles ;
- traçabilité des sources, décisions et résultats.

## Principe fondamental

> La connaissance métier et l'attendu fonctionnel pilotent le code. Le code existant ne constitue pas, à lui seul, la preuve de l'attendu.

## Modules actuels

```text
agent-simulator          moteur agentique, benchmark et planificateur Ollama
knowledge-base           référentiel documentaire gouverné
tools/dataset-validator  validation du dataset agentique
```

## Builds

```bash
./mvnw -f tools/dataset-validator/pom.xml clean verify
./mvnw -f agent-simulator/pom.xml clean verify
./mvnw -f knowledge-base/pom.xml clean verify
```
