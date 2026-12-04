package com.coderforbi.projection.vector.impl;

import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.vector.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Stockage vectoriel en mémoire avant les adaptateurs pgvector ou Qdrant. */
public final class InMemoryVectorProjectionRepositoryImpl implements VectorProjectionRepository {
    private final ConcurrentHashMap<String, VectorProjection> projections = new ConcurrentHashMap<>();

    /** {@inheritDoc} */
    @Override
    public void replaceVersion(String versionId, Collection<VectorProjection> values) {
        deleteVersion(versionId);
        values.forEach(value -> projections.put(value.projectionId(), value));
    }

    /** {@inheritDoc} */
    @Override
    public void deleteVersion(String versionId) {
        projections.entrySet().removeIf(entry -> entry.getValue().versionId().equals(versionId));
    }

    /** {@inheritDoc} */
    @Override
    public List<VectorSearchResult> search(List<Double> queryVector,
            ProjectionFilters filters, int limit) {
        if (queryVector == null || queryVector.isEmpty() || limit < 1) return List.of();
        return projections.values().stream()
                .filter(value -> value.vector().size() == queryVector.size())
                .filter(value -> matches(value, filters))
                .map(value -> new VectorSearchResult(value, cosine(queryVector, value.vector())))
                .sorted(Comparator.comparingDouble(VectorSearchResult::score).reversed()
                        .thenComparing(result -> result.projection().projectionId()))
                .limit(limit)
                .toList();
    }

    private double cosine(List<Double> left, List<Double> right) {
        double dot = 0, leftNorm = 0, rightNorm = 0;
        for (int index = 0; index < left.size(); index++) {
            dot += left.get(index) * right.get(index);
            leftNorm += left.get(index) * left.get(index);
            rightNorm += right.get(index) * right.get(index);
        }
        return leftNorm == 0 || rightNorm == 0 ? 0 : dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private boolean matches(VectorProjection value, ProjectionFilters filters) {
        if (filters.project() != null && !filters.project().equals(value.project())) return false;
        if (filters.domain() != null && !filters.domain().equals(value.domain())) return false;
        return filters.grantedPermissions().isEmpty()
                || !Collections.disjoint(value.permissions(), filters.grantedPermissions());
    }
}
