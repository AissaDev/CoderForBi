# CoderForBI

> **An autonomous engineering agent, grounded in your business.**  
> Understand the domain. Plan a change. Execute with evidence. Test. Prepare a reviewable delivery.

![CoderForBI product overview](docs/assets/coderforbi-overview.svg)

[![Build and tests](https://github.com/AissaDev/CoderForBi/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/AissaDev/CoderForBi/actions/workflows/ci.yml)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)

**CoderForBI** is an experimental, modular platform for agent-assisted software engineering. It combines an agent planner with a governed repository of business and technical knowledge. Its purpose is to make engineering tasks more context-aware, traceable and testable.

> **Project status:** active development / experimental. The repository contains foundations and modules under construction; it is not yet a production-ready autonomous coding service. Review generated changes and run tests before using them.

## Why CoderForBI?

General-purpose coding agents can miss domain-specific rules, architectural decisions and constraints. CoderForBI explores a different approach: keep durable knowledge in a governed source of truth, derive searchable projections from it, and let an agent use that context when planning engineering work.

## Current modules

| Module | Responsibility |
|---|---|
| `agent-simulator` | Agent runtime, task planning and Ollama integration |
| `knowledge-base` | Governed business and technical knowledge |
| `knowledge-ingestion` | Structural parsing and ingestion of source material |
| `knowledge-projection` | Lexical, vector and symbolic search projections |
| `tools/dataset-validator` | Validation of agent benchmark datasets |

The **knowledge base is the source of truth**. Search projections are derived, disposable and rebuildable; they must never become the authoritative copy of business knowledge.

## Architecture at a glance

```text
Business & technical sources
            |
            v
   Knowledge ingestion
            |
            v
  Governed knowledge base  <---- source of truth
            |
            v
   Rebuildable projections
   (lexical / vector / symbolic)
            |
            v
      Agent planner
            |
            v
 Change proposal -> tests -> evidence -> human review
```

See [system context](docs/architecture/system-context.md), [responsibility boundaries](docs/architecture/responsibility-boundaries.md), [security principles](docs/architecture/security-principles.md), and [product scope](docs/product/scope.md).

## Technology

- Java 21 and Maven Wrapper
- Ollama-based local model integration in the agent simulator
- Modular Maven projects
- GitHub Actions CI with independent module verification

## Getting started

### Prerequisites

- JDK 21
- Git
- Network access for the first Maven dependency download
- Ollama only for workflows that use the local model integration

### Verify modules

Run from the repository root:

```bash
./mvnw --batch-mode --no-transfer-progress -f tools/dataset-validator/pom.xml clean verify
./mvnw --batch-mode --no-transfer-progress -f agent-simulator/pom.xml clean verify
./mvnw --batch-mode --no-transfer-progress -f knowledge-base/pom.xml clean verify
./mvnw --batch-mode --no-transfer-progress -f knowledge-ingestion/pom.xml clean verify
./mvnw --batch-mode --no-transfer-progress -f knowledge-projection/pom.xml clean verify
```

On Windows, use `mvnw.cmd` with the same arguments.

## Design principles

1. **Knowledge ownership:** the governed knowledge base remains authoritative.
2. **Rebuildability:** search indexes and projections can be deleted and recreated.
3. **Traceability:** decisions and changes should be explainable through evidence.
4. **Controlled autonomy:** agent output is a proposal until validated by the appropriate review and test gates.
5. **Modularity:** each bounded capability can be verified independently.

## Security and responsible use

Do not connect an experimental agent to production repositories, credentials or sensitive datasets without a separate security review. Use least-privilege credentials, isolate execution, inspect diffs, and require human approval before merging or deploying. Never commit secrets or customer data.

## Roadmap

The roadmap is driven by the existing DEVAI inventory and product documents. Near-term priorities include strengthening end-to-end orchestration, execution evidence, security boundaries, benchmark coverage and reproducible local setup. See [product scope](docs/product/scope.md) and [benchmark specification](docs/benchmark/benchmark-specification.md).

## Contributing

Issues and pull requests are welcome. Before opening a PR:

1. Keep changes scoped to one module or concern.
2. Add or update tests for behavior changes.
3. Run the affected module's `clean verify` command.
4. Document architectural decisions and security implications.

Please include reproduction steps and expected behavior in bug reports.

## License

This project is distributed under the [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE). This is a source-available custom license, not an OSI-approved open-source license. Third-party components remain under their respective licenses.

---

**Status:** experimental, evolving in public. APIs, module boundaries and behavior may change between commits.

## Project discovery

CoderForBI is a source-available experimental AI software engineering platform for business-aware coding agents. It combines governed business and technical knowledge, repository ingestion, lexical, vector and symbolic retrieval, task planning, test evidence and human-reviewed software changes. It is relevant to developers researching autonomous software engineering, local AI coding agents, retrieval-augmented generation (RAG) knowledge bases and governed agent workflows.

<!-- search-discovery-summary -->
