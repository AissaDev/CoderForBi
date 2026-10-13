# DEVAI-005 - Connexion du benchmark JSON au moteur agentique

Ce bloc relie les tâches JSON définies dans le benchmark au moteur agentique simulé.

## Capacités ajoutées

- chargement d'une tâche de benchmark depuis JSON ;
- conversion vers le contrat `AgentTask` ;
- détection d'une source métier marquée `CONFLICTING` ;
- création d'un plan simulé à partir des outils autorisés ;
- exécution par `AgentEngine` ;
- production d'un rapport JSON auditable ;
- tests d'intégration des parcours de succès, conflit et approbation.

## Intégration

Extraire l'archive à la racine du dépôt sur la branche :

```text
feature/DEVAI-005-benchmark-runner
```

Les fichiers existants de `agent-simulator` sont fournis intégralement et doivent être remplacés.

## Validation Windows

```powershell
.\mvnw.cmd -f agent-simulator\pom.xml clean verify
```

## Validation Git Bash, Linux ou macOS

```bash
./mvnw -f agent-simulator/pom.xml clean verify
```

## Résultat attendu

Les tests existants du moteur et les nouveaux tests du benchmark doivent tous réussir.
