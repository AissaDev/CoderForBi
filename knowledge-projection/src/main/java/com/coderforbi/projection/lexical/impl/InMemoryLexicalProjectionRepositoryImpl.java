package com.coderforbi.projection.lexical.impl;

import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.lexical.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Index lexical en mémoire utilisé avant l'adaptateur Lucene. */
public final class InMemoryLexicalProjectionRepositoryImpl implements LexicalProjectionRepository {
    private final ConcurrentHashMap<String, LexicalProjection> projections = new ConcurrentHashMap<>();
    private final DefaultLexicalProjectionServiceImpl normalizer = new DefaultLexicalProjectionServiceImpl();

    /** {@inheritDoc} */
    @Override
    public void replaceVersion(String versionId, Collection<LexicalProjection> values) {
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
    public List<LexicalSearchResult> search(String query, ProjectionFilters filters, int limit) {
        if (query == null || query.isBlank() || limit < 1) return List.of();
        String normalizedQuery = normalizer.normalize(query);
        List<String> terms = List.of(normalizedQuery.split(" "));
        return projections.values().stream()
                .filter(value -> matches(value, filters))
                .map(value -> score(value, normalizedQuery, terms))
                .filter(result -> result.score() > 0)
                .sorted(Comparator.comparingDouble(LexicalSearchResult::score).reversed()
                        .thenComparing(result -> result.projection().projectionId()))
                .limit(limit)
                .toList();
    }

    private LexicalSearchResult score(LexicalProjection value, String query, List<String> terms) {
        String identity = normalizer.normalize(value.title() + " " + value.logicalPath());
        boolean exact = identity.contains(query) || value.normalizedContent().contains(query);
        double score = exact ? 10.0 : 0.0;
        for (String term : terms) {
            score += value.termFrequencies().getOrDefault(term, 0);
            if (identity.contains(term)) score += 2.0;
        }
        return new LexicalSearchResult(value, score, exact);
    }

    private boolean matches(LexicalProjection value, ProjectionFilters filters) {
        if (filters.project() != null && !filters.project().equals(value.project())) return false;
        if (filters.domain() != null && !filters.domain().equals(value.domain())) return false;
        if (!filters.grantedPermissions().isEmpty()
                && Collections.disjoint(value.permissions(), filters.grantedPermissions())) return false;
        return filters.sectionTypes().isEmpty()
                || filters.sectionTypes().contains(value.metadata().get("type"));
    }
}
