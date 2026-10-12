# Vision du produit

## Proposition de valeur

Le produit est un agent de développement supervisé, local-first et multi-LLM, intégré à l’environnement de développement.

Il doit être capable de prendre en charge une demande de développement de bout en bout : comprendre l’attendu métier, analyser un projet, proposer un plan, modifier le code, créer ou adapter les tests, diagnostiquer les échecs, corriger dans une boucle bornée et préparer une livraison contrôlée.

## Principe directeur

> La règle métier et l’attendu fonctionnel pilotent le code. Le code existant est une implémentation observable, mais il ne constitue jamais, à lui seul, la preuve de l’attendu.

## Sources de compréhension

L’agent rapproche trois réalités :

1. **Réalité métier** : règles, tickets, critères d’acceptation, documentation et décisions validées.
2. **Réalité technique** : code, architecture, tests, configuration, Git et pipeline.
3. **Réalité opérationnelle** : comportement observé, logs, erreurs, rapports de tests et environnement.

## Piliers

### Project Intelligence

Comprendre la structure, les symboles, les dépendances, les API, les données, les tests et les conventions du projet.

### Business Knowledge

Retrouver les règles métier, leur version, leur statut, leurs exceptions et leur provenance.

### Agentic Development

Planifier, appeler des outils, modifier, tester, diagnostiquer et corriger dans des limites explicites.

### Controlled Delivery

Contrôler Git, les approbations, les commits, le push, la Pull Request, la sécurité et l’audit.

## Résultat attendu

Le résultat d’une tâche ne doit pas seulement déclarer que le build réussit. Il doit fournir :

- les règles et critères utilisés ;
- les preuves documentaires ;
- les hypothèses restantes ;
- les fichiers modifiés ;
- les validations techniques exécutées ;
- les éventuelles contradictions ;
- les actions nécessitant encore une approbation.
