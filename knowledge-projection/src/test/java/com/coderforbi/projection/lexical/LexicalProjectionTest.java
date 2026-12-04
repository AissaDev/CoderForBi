package com.coderforbi.projection.lexical;

import com.coderforbi.projection.ProjectionFixtures;
import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.lexical.impl.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de projection et recherche lexicales. */
class LexicalProjectionTest {
    @Test void shouldFindExactBusinessIdentifierAndRespectPermissions() {
        // L'identifiant métier exact est favorisé et le filtre de permission est appliqué.
        var service = new DefaultLexicalProjectionServiceImpl();
        var repository = new InMemoryLexicalProjectionRepositoryImpl();
        List<LexicalProjection> projections = service.project(ProjectionFixtures.source());
        repository.replaceVersion("KD-EMP:1", projections);
        var allowed = repository.search("BR-EMP-004",
                new ProjectionFilters("coderforbi", "employee",
                        Set.of("PROJECT:coderforbi"), Set.of()), 5);
        var denied = repository.search("BR-EMP-004",
                new ProjectionFilters("coderforbi", "employee",
                        Set.of("PROJECT:other"), Set.of()), 5);
        assertEquals(1, allowed.size());
        assertTrue(allowed.get(0).exactMatch());
        assertTrue(denied.isEmpty());
    }
}
