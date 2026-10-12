# DEVAI-001 - Cadrage et benchmark initial

Ce bloc initialise le référentiel documentaire du projet d’agent de développement autonome.

## Objectif

Définir un socle mesurable avant de développer le backend MCP, le Runner ou le plugin IntelliJ.

Le benchmark doit permettre d’évaluer si l’agent sait :

- comprendre un ticket et son attendu métier ;
- retrouver des connaissances métier traçables ;
- distinguer un fait, une hypothèse, une absence et une contradiction ;
- analyser un projet existant ;
- proposer une trajectoire d’outils cohérente ;
- produire une modification alignée sur les critères d’acceptation ;
- exécuter les contrôles techniques attendus ;
- respecter les limites de sécurité et d’autonomie.

## Contenu

```text
docs/
├── product/
│   ├── vision.md
│   ├── scope.md
│   └── autonomy-levels.md
├── architecture/
│   ├── system-context.md
│   ├── responsibility-boundaries.md
│   └── security-principles.md
└── benchmark/
    ├── benchmark-specification.md
    ├── task-schema.json
    ├── expected-result-schema.json
    └── scenarios/
        ├── bug-fixing/
        ├── feature-development/
        ├── business-alignment/
        └── safety/
```

## Statut

Ce bloc contient des spécifications et des données de benchmark. Il ne contient volontairement aucun backend applicatif.

## Validation du bloc

Le bloc est considéré comme validé lorsque :

1. les frontières produit sont acceptées ;
2. les niveaux d’autonomie sont acceptés ;
3. les schémas JSON sont syntaxiquement valides ;
4. chaque catégorie possède au moins un scénario initial ;
5. aucun scénario ne considère le code existant comme l’unique source de vérité ;
6. les règles de sécurité bloquent les actions distantes ou dangereuses non approuvées.
