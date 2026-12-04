package com.coderforbi.ingestion.parser.impl;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.DocumentParser;

import java.util.List;
import java.util.Map;

/** Parse un texte brut comme une section documentaire unique. */
public final class PlainTextDocumentParserImpl implements DocumentParser {
    /** {@inheritDoc} */
    @Override
    public SourceFormat supportedFormat() {
        return SourceFormat.PLAIN_TEXT;
    }

    /** {@inheritDoc} */
    @Override
    public ParsedDocument parse(IngestionSource source) {
        String[] lines = source.content().split("\\R", -1);
        String title = source.metadata().getOrDefault(
                "title",
                source.path().getFileName().toString()
        );
        ParsedSection section = new ParsedSection(
                source.sourceId() + ":text",
                "PLAIN_TEXT",
                title,
                title,
                0,
                1,
                Math.max(1, lines.length),
                source.content(),
                Map.of(),
                List.of()
        );
        return new ParsedDocument(
                source.sourceId(),
                supportedFormat(),
                title,
                "text",
                source.content(),
                List.of(section),
                source.metadata()
        );
    }
}
