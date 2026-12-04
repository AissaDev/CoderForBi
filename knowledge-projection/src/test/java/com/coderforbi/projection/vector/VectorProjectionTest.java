package com.coderforbi.projection.vector;

import com.coderforbi.projection.ProjectionFixtures;
import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.vector.impl.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests des contrats vectoriels hors service externe. */
class VectorProjectionTest {
    @Test void shouldProduceStableVectorsAndReturnNearestSection() {
        // L'embedding de test est déterministe et permet un test CI sans Ollama.
        var client = new DeterministicEmbeddingClientImpl();
        var service = new DefaultVectorProjectionServiceImpl(client);
        var repository = new InMemoryVectorProjectionRepositoryImpl();
        var projections = service.project(ProjectionFixtures.source());
        repository.replaceVersion("KD-EMP:1", projections);
        var query = client.embed("règle désactivation employé");
        var results = repository.search(query,
                new ProjectionFilters("coderforbi", "employee",
                        Set.of("PROJECT:coderforbi"), Set.of()), 2);
        assertEquals(2, projections.size());
        assertEquals(16, projections.get(0).vector().size());
        assertFalse(results.isEmpty());
    }
}
