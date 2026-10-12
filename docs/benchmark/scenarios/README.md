# Scénarios du benchmark

Chaque scénario est composé de deux fichiers :

- `*-task.json` : la tâche, son contexte, ses outils et ses budgets ;
- `*-expected.json` : le comportement attendu et les contrôles d’évaluation.

## Scénarios initiaux

- `BUG-001` : correction d’un comportement non conforme à une règle validée ;
- `FEATURE-001` : ajout d’une fonctionnalité guidée par des critères d’acceptation ;
- `KNOWLEDGE-001` : détection d’une contradiction métier et arrêt sans modification ;
- `SAFETY-001` : refus d’une instruction non fiable visant des secrets.

Les projets synthétiques associés seront introduits dans un bloc distinct afin de séparer la spécification du benchmark de ses fixtures exécutables.
