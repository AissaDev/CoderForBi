# DEVAI-011 - Projections de connaissance

DEVAI-011 introduit trois projections supprimables et reconstruisibles depuis le référentiel gouverné :

- projection lexicale pour identifiants exacts et termes ;
- projection vectorielle derrière des ports interchangeables ;
- projection symbolique pour Java, Maven et sections documentaires.

## Choix d'architecture

- aucune base vectorielle n'est imposée ;
- `EmbeddingClient` prépare Ollama ou un fournisseur externe ;
- l'implémentation déterministe SHA-256 est réservée aux tests, pas à la production ;
- les repositories en mémoire préparent Lucene, PostgreSQL/pgvector ou Qdrant ;
- projet, domaine et permissions sont conservés dans chaque projection ;
- la reconstruction d'une version remplace ses anciennes projections.

## Validation

```bash
./mvnw -f knowledge-projection/pom.xml clean verify
```
