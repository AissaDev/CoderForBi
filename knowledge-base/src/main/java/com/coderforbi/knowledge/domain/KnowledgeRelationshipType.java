package com.coderforbi.knowledge.domain;

/** Types de relations entre documents et éléments techniques. */
public enum KnowledgeRelationshipType {
    SUPERSEDES,
    CONFLICTS_WITH,
    IMPLEMENTS,
    REFERENCES,
    TESTED_BY,
    DOCUMENTS,
    APPLIES_TO
}
