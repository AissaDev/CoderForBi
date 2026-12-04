package com.coderforbi.ingestion.service;

import com.coderforbi.ingestion.domain.IngestionSource;
import com.coderforbi.ingestion.domain.ParsedDocument;

/** Orchestre la détection et le parsing d'une source de connaissance. */
public interface KnowledgeIngestionService {
    /** Analyse la source avec le parseur adapté. */
    ParsedDocument ingest(IngestionSource source);
}
