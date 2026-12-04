package com.coderforbi.ingestion.parser;

import com.coderforbi.ingestion.domain.IngestionSource;
import com.coderforbi.ingestion.domain.ParsedDocument;
import com.coderforbi.ingestion.domain.SourceFormat;

/** Port de parsing structurel d'un format documentaire. */
public interface DocumentParser {
    /** Retourne le format pris en charge. */
    SourceFormat supportedFormat();
    /** Analyse une source et conserve sa structure pertinente. */
    ParsedDocument parse(IngestionSource source);
}
