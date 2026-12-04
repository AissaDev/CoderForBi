# DEVAI-009 - Référentiel documentaire gouverné

Ce module constitue la source de vérité documentaire de CoderForBI. Il apporte :

- identité stable des documents ;
- versionnement immuable des contenus ;
- SHA-256 normalisé ;
- statuts de gouvernance ;
- périodes d'applicabilité ;
- provenance et permissions ;
- relations de succession, implémentation, test et contradiction ;
- repository en mémoire indépendant de l'infrastructure ;
- tests des règles de gouvernance.

Les futurs index lexical, vectoriel, symbolique et graphique seront des projections reconstruisibles depuis ce référentiel.

## Validation

```bash
./mvnw -f knowledge-base/pom.xml clean verify
```
