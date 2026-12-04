package com.coderforbi.ingestion.registry;

import com.coderforbi.ingestion.domain.SourceFormat;
import com.coderforbi.ingestion.parser.DocumentParser;

/** Résout le parseur adapté au format détecté. */
public interface DocumentParserRegistry {
    /** Retourne le parseur enregistré pour le format. */
    DocumentParser requireParser(SourceFormat format);
}
