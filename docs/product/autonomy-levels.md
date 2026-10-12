# Niveaux d’autonomie

## Niveau 0 - Conseil

L’agent analyse et explique. Il ne modifie aucun fichier et n’exécute aucune commande.

## Niveau 1 - Modification supervisée

L’agent propose un plan et un diff. Toute application de modification nécessite une approbation.

## Niveau 2 - Développement local autonome

L’agent peut modifier le workspace local, compiler, exécuter les tests et tenter des corrections bornées. Toute action distante reste interdite sans approbation.

## Niveau 3 - Livraison supervisée

L’agent peut préparer une branche, un commit, un push et une Pull Request en brouillon. Le push et la création de la Pull Request nécessitent une approbation explicite.

## Niveau 4 - Autonomie contrôlée

L’agent peut dérouler une trajectoire complète uniquement dans le cadre de politiques préconfigurées, de permissions explicites et d’un audit exhaustif.

## Niveau par défaut du MVP

Le niveau par défaut est le **niveau 1**.

Le niveau 2 peut être activé par l’utilisateur pour un workspace identifié. Les niveaux 3 et 4 ne sont jamais implicites.

## Règles communes

- une action refusée ne doit pas être contournée ;
- une contradiction métier bloque la décision fonctionnelle ;
- l’épuisement du budget de tentatives arrête la boucle ;
- l’agent doit restituer un état terminal explicite ;
- le passage à un niveau supérieur doit être visible et traçable.
