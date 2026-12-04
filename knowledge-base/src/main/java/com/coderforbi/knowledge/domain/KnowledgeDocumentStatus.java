package com.coderforbi.knowledge.domain;

/** États de gouvernance d'une version documentaire. */
public enum KnowledgeDocumentStatus {
    DRAFT,
    VALIDATED,
    DEPRECATED,
    ARCHIVED,
    CONFLICTING,
    UNKNOWN
}
