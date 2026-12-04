package com.coderforbi.projection.service.impl;

import com.coderforbi.projection.domain.ProjectionSourceDocument;
import com.coderforbi.projection.lexical.*;
import com.coderforbi.projection.service.*;
import com.coderforbi.projection.symbolic.*;
import com.coderforbi.projection.vector.*;

import java.util.List;

/** Implémentation de la reconstruction des projections supprimables. */
public final class KnowledgeProjectionServiceImpl implements KnowledgeProjectionService {
    private final LexicalProjectionService lexicalService;
    private final LexicalProjectionRepository lexicalRepository;
    private final VectorProjectionService vectorService;
    private final VectorProjectionRepository vectorRepository;
    private final SymbolicProjectionService symbolicService;
    private final SymbolProjectionRepository symbolicRepository;

    /** Construit l'orchestrateur avec ses ports explicites. */
    public KnowledgeProjectionServiceImpl(
            LexicalProjectionService lexicalService,
            LexicalProjectionRepository lexicalRepository,
            VectorProjectionService vectorService,
            VectorProjectionRepository vectorRepository,
            SymbolicProjectionService symbolicService,
            SymbolProjectionRepository symbolicRepository
    ) {
        this.lexicalService = lexicalService;
        this.lexicalRepository = lexicalRepository;
        this.vectorService = vectorService;
        this.vectorRepository = vectorRepository;
        this.symbolicService = symbolicService;
        this.symbolicRepository = symbolicRepository;
    }

    /** {@inheritDoc} */
    @Override
    public ProjectionSummary rebuild(ProjectionSourceDocument source) {
        List<LexicalProjection> lexical = lexicalService.project(source);
        List<VectorProjection> vectors = vectorService.project(source);
        SymbolicProjectionResult symbolic = symbolicService.project(source);
        lexicalRepository.replaceVersion(source.versionId(), lexical);
        vectorRepository.replaceVersion(source.versionId(), vectors);
        symbolicRepository.replaceVersion(source.versionId(), symbolic);
        return new ProjectionSummary(source.documentId(), source.versionId(), lexical.size(),
                vectors.size(), symbolic.symbols().size(), symbolic.relations().size());
    }

    /** {@inheritDoc} */
    @Override
    public void deleteVersion(String versionId) {
        lexicalRepository.deleteVersion(versionId);
        vectorRepository.deleteVersion(versionId);
        symbolicRepository.deleteVersion(versionId);
    }
}
