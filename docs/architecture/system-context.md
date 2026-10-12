# Contexte système

## Vue d’ensemble

```text
Utilisateur
    │
    ▼
Plugin IntelliJ en Java
    │ MCP ou API locale contrôlée
    ▼
Backend Java / Spring Boot
    ├── orchestrateur de session
    ├── politiques de sécurité
    ├── outils MCP
    ├── audit
    └── connecteurs
         │
         ├── LLM local ou externe
         ├── RAG métier et technique
         ├── Runner sécurisé
         ├── Jira
         ├── Git et GitHub
         └── systèmes documentaires
```

## Plugin IntelliJ

Le plugin reste un client léger. Il prend en charge :

- le chat ;
- la sélection et l’affichage du contexte ;
- le plan ;
- les demandes d’approbation ;
- les diffs ;
- la progression ;
- les résultats de tests ;
- l’arrêt d’une session ;
- la configuration de la connexion.

## Backend Spring Boot

Le backend contrôle :

- les sessions ;
- les outils ;
- les autorisations ;
- les budgets ;
- les approbations ;
- les connecteurs ;
- l’audit ;
- les résultats structurés.

## LLM et entraînement

Le LLM interprète, planifie, sélectionne les outils, analyse les résultats et propose les modifications. L’entraînement cible la méthode de travail et le comportement agentique.

## RAG

Le RAG fournit la connaissance actualisable, avec provenance, statut, version et contrôle d’accès.

## Runner

Le Runner exécute les opérations locales autorisées et retourne des résultats structurés. Il ne décide pas de la règle métier applicable.
