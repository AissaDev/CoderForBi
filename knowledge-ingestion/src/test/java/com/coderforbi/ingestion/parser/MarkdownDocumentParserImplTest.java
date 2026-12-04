package com.coderforbi.ingestion.parser;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.impl.MarkdownDocumentParserImpl;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du découpage structurel Markdown. */
class MarkdownDocumentParserImplTest {
    @Test void shouldExtractHeadingHierarchy() {
        // Les titres deviennent des sections ordonnées avec un chemin hiérarchique.
        IngestionSource source = new IngestionSource("MD-1", Path.of("sample.md"),
                SourceFormat.MARKDOWN, "# Titre\n\n## Section\nTexte\n### Détail\nSuite",
                Instant.parse("2026-12-04T20:00:00Z"), Map.of());
        ParsedDocument result = new MarkdownDocumentParserImpl().parse(source);
        assertEquals("Titre", result.title());
        assertEquals(3, result.sections().size());
        assertEquals("Titre / Section / Détail", result.sections().get(2).logicalPath());
        assertTrue(result.sections().get(1).content().contains("Texte"));
    }
}
