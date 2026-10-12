# Frontières de responsabilité

## LLM

Le LLM peut :

- interpréter la tâche ;
- analyser le contexte ;
- proposer un plan ;
- demander un appel d’outil ;
- générer un correctif ;
- analyser une sortie d’outil ;
- préparer une restitution.

Le LLM ne peut pas, à lui seul :

- exécuter une commande ;
- accorder une permission ;
- contourner une approbation ;
- déclarer une règle métier valide sans source ;
- pousser du code ;
- créer une Pull Request distante.

## RAG

Le RAG retrouve et classe des éléments de connaissance. Il ne remplace pas le référentiel documentaire et ne transforme pas un document non validé en règle applicable.

## Backend

Le backend :

- valide les entrées ;
- applique les politiques ;
- contrôle les appels d’outils ;
- exécute ou délègue l’exécution ;
- journalise les actions ;
- gère les états de session ;
- impose les limites.

Le backend ne doit pas contenir une logique spécifique codée pour chaque bug ou fonctionnalité du projet analysé.

## Runner

Le Runner :

- lit et modifie les fichiers autorisés ;
- lance les commandes autorisées ;
- gère les processus ;
- collecte les résultats ;
- applique les délais et limites de ressources configurés.

## Plugin

Le plugin :

- présente les informations ;
- collecte les décisions de l’utilisateur ;
- transmet le contexte IDE autorisé ;
- ne porte pas le RAG lourd, l’entraînement ou l’orchestration complète.

## Utilisateur

L’utilisateur conserve l’autorité sur :

- les arbitrages métier ;
- les actions distantes ;
- les opérations dangereuses ;
- le niveau d’autonomie ;
- l’acceptation finale du changement.
