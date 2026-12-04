package com.coderforbi.projection.symbolic;

import com.coderforbi.projection.ProjectionFixtures;
import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.symbolic.impl.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de la projection des symboles techniques. */
class SymbolicProjectionTest {
    @Test void shouldProjectAndFindJavaMethodByQualifiedName() {
        // La méthode Java est retrouvée par nom simple ou qualifié.
        var service = new DefaultSymbolicProjectionServiceImpl();
        var repository = new InMemorySymbolProjectionRepositoryImpl();
        var result = service.project(ProjectionFixtures.source());
        repository.replaceVersion("KD-EMP:1", result);
        var matches = repository.search("EmployeeService#deactivate",
                new ProjectionFilters("coderforbi", "employee",
                        Set.of("PROJECT:coderforbi"), Set.of("JAVA_METHOD")), 5);
        assertEquals(1, matches.size());
        assertEquals(SymbolKind.JAVA_METHOD, matches.get(0).kind());
    }
}
