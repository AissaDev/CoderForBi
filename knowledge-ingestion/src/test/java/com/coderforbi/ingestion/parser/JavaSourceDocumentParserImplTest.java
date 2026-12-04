package com.coderforbi.ingestion.parser;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.impl.JavaSourceDocumentParserImpl;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de l'extraction légère des symboles Java. */
class JavaSourceDocumentParserImplTest {
    @Test void shouldExtractPackageTypeMethodAndAnnotations() {
        // Le parseur identifie le type principal et la méthode sans compilation du projet.
        String content = """
                package com.coderforbi.employee;
                import java.util.Objects;
                @Service
                public final class EmployeeService {
                    @Transactional
                    public void deactivate(String employeeId) {
                    }
                }
                """;
        IngestionSource source = new IngestionSource("JAVA-1", Path.of("EmployeeService.java"),
                SourceFormat.JAVA_SOURCE, content, Instant.now(), Map.of());
        ParsedDocument result = new JavaSourceDocumentParserImpl().parse(source);
        assertEquals("EmployeeService", result.title());
        assertEquals("com.coderforbi.employee", result.metadata().get("package"));
        assertTrue(result.sections().stream().anyMatch(section -> section.type().equals("JAVA_TYPE")));
        assertTrue(result.sections().stream().anyMatch(section ->
                section.logicalPath().equals("com.coderforbi.employee.EmployeeService#deactivate")));
    }
}
