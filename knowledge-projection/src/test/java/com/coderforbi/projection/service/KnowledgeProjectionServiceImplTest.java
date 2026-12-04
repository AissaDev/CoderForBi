package com.coderforbi.projection.service;

import com.coderforbi.projection.ProjectionFixtures;
import com.coderforbi.projection.lexical.impl.*;
import com.coderforbi.projection.service.impl.KnowledgeProjectionServiceImpl;
import com.coderforbi.projection.symbolic.impl.*;
import com.coderforbi.projection.vector.impl.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de reconstruction coordonnée des projections. */
class KnowledgeProjectionServiceImplTest {
    @Test void shouldRebuildAllProjectionFamilies() {
        // Une même version alimente les projections lexicale, vectorielle et symbolique.
        var lexicalRepository = new InMemoryLexicalProjectionRepositoryImpl();
        var vectorRepository = new InMemoryVectorProjectionRepositoryImpl();
        var symbolicRepository = new InMemorySymbolProjectionRepositoryImpl();
        var embedding = new DeterministicEmbeddingClientImpl();
        var service = new KnowledgeProjectionServiceImpl(
                new DefaultLexicalProjectionServiceImpl(), lexicalRepository,
                new DefaultVectorProjectionServiceImpl(embedding), vectorRepository,
                new DefaultSymbolicProjectionServiceImpl(), symbolicRepository
        );
        ProjectionSummary summary = service.rebuild(ProjectionFixtures.source());
        assertEquals(2, summary.lexicalCount());
        assertEquals(2, summary.vectorCount());
        assertEquals(2, summary.symbolCount());
        assertEquals(2, summary.relationCount());
    }
}
