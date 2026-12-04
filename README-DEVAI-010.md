# DEVAI-010 - Ingestion et parsing structurel

DEVAI-010 transforme les sources brutes en documents structurés avant leur projection dans les futurs index RAG.

## Formats initiaux

- Markdown ;
- texte brut ;
- source Java ;
- POM Maven.

## Principes

- le contenu original est conservé ;
- les sections conservent chemin logique, ordre et lignes sources ;
- le parsing XML désactive DTD et entités externes ;
- un format inconnu est rejeté explicitement ;
- les parsers restent indépendants du stockage et du futur moteur vectoriel ;
- l'analyse Java légère sera complétée par une projection AST/symbolique dans DEVAI-011.

## Validation

```bash
./mvnw -f knowledge-ingestion/pom.xml clean verify
```
