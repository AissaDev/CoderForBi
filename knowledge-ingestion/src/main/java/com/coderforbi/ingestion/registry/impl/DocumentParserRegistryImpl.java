package com.coderforbi.ingestion.registry.impl;

import com.coderforbi.ingestion.domain.SourceFormat;
import com.coderforbi.ingestion.parser.DocumentParser;
import com.coderforbi.ingestion.registry.DocumentParserRegistry;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/** Registre immuable des parseurs structurels. */
public final class DocumentParserRegistryImpl implements DocumentParserRegistry {
    private final Map<SourceFormat, DocumentParser> parsers;

    /** Construit le registre et refuse deux parseurs pour un même format. */
    public DocumentParserRegistryImpl(Collection<DocumentParser> parsers) {
        EnumMap<SourceFormat, DocumentParser> indexed = new EnumMap<>(SourceFormat.class);
        for (DocumentParser parser : parsers) {
            DocumentParser previous = indexed.put(parser.supportedFormat(), parser);
            if (previous != null) {
                throw new IllegalArgumentException(
                        "Plusieurs parseurs enregistrés pour " + parser.supportedFormat()
                );
            }
        }
        this.parsers = Map.copyOf(indexed);
    }

    /** {@inheritDoc} */
    @Override
    public DocumentParser requireParser(SourceFormat format) {
        DocumentParser parser = parsers.get(format);
        if (parser == null) {
            throw new IllegalArgumentException("Aucun parseur enregistré pour " + format);
        }
        return parser;
    }
}
