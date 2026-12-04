package com.coderforbi.projection.vector.impl;

import com.coderforbi.projection.domain.*;
import com.coderforbi.projection.vector.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Génère une projection vectorielle par section non vide. */
public final class DefaultVectorProjectionServiceImpl implements VectorProjectionService {
    private final EmbeddingClient embeddingClient;

    /** Construit le service avec un fournisseur d'embeddings interchangeable. */
    public DefaultVectorProjectionServiceImpl(EmbeddingClient embeddingClient) {
        this.embeddingClient = embeddingClient;
    }

    /** {@inheritDoc} */
    @Override
    public List<VectorProjection> project(ProjectionSourceDocument source) {
        List<VectorProjection> result = new ArrayList<>();
        for (ProjectionSourceSection section : source.sections()) {
            String content = String.join("\n", source.title(), section.title(),
                    section.logicalPath(), section.content()).strip();
            if (content.isBlank()) continue;
            Map<String, String> metadata = new LinkedHashMap<>(source.metadata());
            metadata.putAll(section.metadata());
            metadata.put("sectionType", section.type());
            result.add(new VectorProjection(
                    source.versionId() + ":vec:" + section.sectionId(), source.documentId(),
                    source.versionId(), section.sectionId(), source.project(), source.domain(),
                    source.permissions(), embeddingClient.modelId(), embeddingClient.embed(content),
                    section.content(), metadata
            ));
        }
        return List.copyOf(result);
    }
}
