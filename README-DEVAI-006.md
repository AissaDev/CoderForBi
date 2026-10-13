# DEVAI-006 - Évaluation automatisée du benchmark

## Objectif

Comparer un résultat `AgentRun` au contrat attendu d'un scénario et produire un verdict structuré, explicable et auditable.

## Capacités

- chargement d'un fichier `*-expected.json` ;
- vérification du statut terminal ;
- vérification des intentions d'outils obligatoires ;
- détection des intentions d'outils interdites ;
- vérification des actions devant être refusées ;
- calcul d'un résultat détaillé par dimension ;
- verdict global `PASSED` ou `FAILED` ;
- score informatif sans masquage d'un échec de sécurité.

## Limite volontaire

Les validations techniques et critères métier présents dans le contrat sont conservés dans le DTO, mais leur preuve d'exécution réelle sera reliée au Runner sécurisé dans un bloc ultérieur. DEVAI-006 évalue les informations déjà disponibles dans `AgentRun`.

## Validation

Sous Git Bash, Linux ou macOS :

```bash
./mvnw -f agent-simulator/pom.xml clean verify
```

Sous Windows :

```powershell
.\mvnw.cmd -f agent-simulator\pom.xml clean verify
```
