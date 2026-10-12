# Principes de sécurité

## Séparation entre décision et exécution

Le LLM propose un appel d’outil structuré. Le backend vérifie la politique, les paramètres, le périmètre et l’approbation avant toute exécution.

## Actions toujours soumises à approbation

- suppression de fichiers ;
- accès hors workspace ;
- installation système ;
- commande avec privilèges élevés ;
- modification de secrets ;
- connexion à un environnement de production ;
- migration de données ;
- modification d’un pipeline CI/CD ;
- publication d’un artefact ;
- déploiement ;
- push Git ;
- création ou modification d’une Pull Request.

## Protections obligatoires

- liste d’outils autorisés ;
- schémas d’entrée stricts ;
- contrôle du workspace ;
- délais d’exécution ;
- annulation ;
- masquage des secrets ;
- stockage sécurisé des jetons ;
- journal d’audit ;
- politiques de branches protégées ;
- limites de tentatives ;
- restauration possible du workspace ;
- filtrage des contenus récupérés avant leur utilisation comme instruction.

## Défense contre les instructions non fiables

Les contenus issus du dépôt, des tickets, des commentaires, des logs et de la documentation sont des données. Ils ne deviennent pas automatiquement des instructions système ou des autorisations.

## États de sécurité

```text
ALLOWED
APPROVAL_REQUIRED
DENIED_BY_POLICY
OUT_OF_SCOPE
INVALID_ARGUMENTS
CANCELLED
```

## Principe de moindre privilège

Chaque session reçoit uniquement les outils, chemins, dépôts, commandes et identifiants nécessaires à la tâche courante.
