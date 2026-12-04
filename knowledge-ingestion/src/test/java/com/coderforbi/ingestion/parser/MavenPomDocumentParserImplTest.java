package com.coderforbi.ingestion.parser;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.impl.MavenPomDocumentParserImpl;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du parsing sécurisé des POM Maven. */
class MavenPomDocumentParserImplTest {
    @Test void shouldExtractCoordinatesDependenciesAndPlugins() throws Exception {
        // Le POM est transformé en sections exploitables par les futurs index.
        Path path = Path.of(getClass().getResource("/samples/pom.xml").toURI());
        IngestionSource source = new IngestionSource("POM-1", path, SourceFormat.MAVEN_POM,
                Files.readString(path), Instant.now(), Map.of());
        ParsedDocument result = new MavenPomDocumentParserImpl().parse(source);
        assertEquals("sample-module", result.title());
        assertEquals("com.coderforbi", result.metadata().get("groupId"));
        assertTrue(result.sections().stream().anyMatch(section ->
                section.type().equals("MAVEN_DEPENDENCY")));
        assertTrue(result.sections().stream().anyMatch(section ->
                section.type().equals("MAVEN_PLUGIN")));
    }
}
