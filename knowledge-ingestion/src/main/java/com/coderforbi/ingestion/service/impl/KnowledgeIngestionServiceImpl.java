package com.coderforbi.ingestion.service.impl;

import com.coderforbi.ingestion.domain.IngestionSource;
import com.coderforbi.ingestion.domain.ParsedDocument;
import com.coderforbi.ingestion.parser.DocumentParser;
import com.coderforbi.ingestion.registry.DocumentParserRegistry;
import com.coderforbi.ingestion.service.KnowledgeIngestionService;

/** Implémentation du pipeline de parsing synchrone initial. */
public final class KnowledgeIngestionServiceImpl implements KnowledgeIngestionService {
    private final DocumentParserRegistry parserRegistry;

    /** Construit le service à partir du registre de parseurs. */
    public KnowledgeIngestionServiceImpl(DocumentParserRegistry parserRegistry) {
        this.parserRegistry = parserRegistry;
    }

    /** {@inheritDoc} */
    @Override
    public ParsedDocument ingest(IngestionSource source) {
        DocumentParser parser = parserRegistry.requireParser(source.format());
        return parser.parse(source);
    }
}
