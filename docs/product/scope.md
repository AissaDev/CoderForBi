# Périmètre du produit

## Périmètre du premier MVP

- IDE initial : IntelliJ IDEA ;
- plugin : Java avec l’IntelliJ Platform SDK et Gradle ;
- backend et Runner : Java 21, Spring Boot et Maven ;
- protocole d’outils : MCP ;
- entraînement et expérimentation RAG : Python ;
- projet cible initial : Java avec Spring Boot ;
- builds initiaux : Maven ;
- tests initiaux : JUnit et tests d’intégration du projet ;
- fournisseur local initial : Ollama ou endpoint compatible configuré ;
- gestion de sources initiale : Git local et GitHub ;
- sources de connaissance initiales : Markdown et ticket Jira ;
- livraison distante : branche et Pull Request en brouillon après approbation.

## Capacités incluses

- analyse d’un projet existant ;
- recherche hybride dans la connaissance métier et technique ;
- provenance des informations ;
- qualification des exigences ;
- génération d’un plan ;
- modification multi-fichiers ;
- tests ciblés, unitaires, d’intégration et TNR ;
- analyse des erreurs et correction bornée ;
- diff final ;
- rapport de traçabilité ;
- préparation du commit et de la Pull Request.

## Hors périmètre initial

- prise en charge de tous les langages ;
- prise en charge de tous les IDE ;
- fusion automatique des Pull Requests ;
- déploiement autonome ;
- accès automatique à la production ;
- résolution automatique d’un conflit métier ;
- décision fonctionnelle sans preuve ni approbation ;
- orchestration multi-agent complexe ;
- complétion inline avancée comparable à un produit mature ;
- entraînement automatique sur toutes les sorties de l’agent.

## Contraintes structurantes

- le LLM ne reçoit pas de shell libre ;
- le backend valide chaque appel d’outil ;
- les actions sensibles nécessitent une approbation ;
- les trajectoires sont auditables ;
- les boucles de correction sont bornées ;
- la connaissance changeante reste dans le RAG ;
- l’entraînement porte principalement sur la méthode de travail ;
- l’index de recherche est reconstruisible depuis les sources documentaires.
