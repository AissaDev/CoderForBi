package com.coderforbi.ingestion.service;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.impl.*;
import com.coderforbi.ingestion.registry.impl.DocumentParserRegistryImpl;
import com.coderforbi.ingestion.service.impl.KnowledgeIngestionServiceImpl;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests d'orchestration du registre et des parseurs. */
class KnowledgeIngestionServiceImplTest {
    @Test void shouldRouteSourceToMatchingParser() {
        // Le service utilise le format déclaré pour choisir le parseur Markdown.
        KnowledgeIngestionService service = new KnowledgeIngestionServiceImpl(
                new DocumentParserRegistryImpl(List.of(
                        new MarkdownDocumentParserImpl(),
                        new PlainTextDocumentParserImpl(),
                        new JavaSourceDocumentParserImpl(),
                        new MavenPomDocumentParserImpl()
                ))
        );
        IngestionSource source = IngestionSource.detected("MD-1", Path.of("README.md"),
                "# CoderForBI\nContenu", Instant.now(), Map.of());
        ParsedDocument result = service.ingest(source);
        assertEquals(SourceFormat.MARKDOWN, result.format());
        assertEquals("CoderForBI", result.title());
    }

    @Test void shouldRejectUnsupportedExtension() {
        // Un format non déclaré ne doit pas être interprété silencieusement comme du texte.
        assertThrows(IllegalArgumentException.class, () -> SourceFormat.detect(Path.of("archive.pdf")));
    }
}
