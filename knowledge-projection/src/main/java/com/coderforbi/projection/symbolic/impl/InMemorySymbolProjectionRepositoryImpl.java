package com.coderforbi.projection.symbolic.impl;

import com.coderforbi.projection.domain.ProjectionFilters;
import com.coderforbi.projection.symbolic.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Index symbolique local avant l'adaptateur AST et graphe persisté. */
public final class InMemorySymbolProjectionRepositoryImpl implements SymbolProjectionRepository {
    private final ConcurrentHashMap<String, SymbolProjection> symbols = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, SymbolRelation> relations = new ConcurrentHashMap<>();

    /** {@inheritDoc} */
    @Override
    public void replaceVersion(String versionId, SymbolicProjectionResult result) {
        deleteVersion(versionId);
        result.symbols().forEach(symbol -> symbols.put(symbol.symbolId(), symbol));
        result.relations().forEach(relation -> relations.put(relation.relationId(), relation));
    }

    /** {@inheritDoc} */
    @Override
    public void deleteVersion(String versionId) {
        Set<String> removed = new HashSet<>();
        symbols.entrySet().removeIf(entry -> {
            boolean match = entry.getValue().versionId().equals(versionId);
            if (match) removed.add(entry.getKey());
            return match;
        });
        relations.entrySet().removeIf(entry -> removed.contains(entry.getValue().sourceSymbolId())
                || removed.contains(entry.getValue().targetReference()));
    }

    /** {@inheritDoc} */
    @Override
    public List<SymbolProjection> search(String query, ProjectionFilters filters, int limit) {
        if (query == null || query.isBlank() || limit < 1) return List.of();
        String normalized = query.toLowerCase(Locale.ROOT);
        return symbols.values().stream()
                .filter(value -> matches(value, filters))
                .filter(value -> value.name().toLowerCase(Locale.ROOT).contains(normalized)
                        || value.qualifiedName().toLowerCase(Locale.ROOT).contains(normalized))
                .sorted(Comparator.comparing((SymbolProjection value) ->
                                !value.qualifiedName().equalsIgnoreCase(query))
                        .thenComparing(SymbolProjection::qualifiedName))
                .limit(limit)
                .toList();
    }

    private boolean matches(SymbolProjection value, ProjectionFilters filters) {
        if (filters.project() != null && !filters.project().equals(value.project())) return false;
        if (filters.domain() != null && !filters.domain().equals(value.domain())) return false;
        if (!filters.grantedPermissions().isEmpty()
                && Collections.disjoint(value.permissions(), filters.grantedPermissions())) return false;
        return filters.sectionTypes().isEmpty()
                || filters.sectionTypes().contains(value.kind().name());
    }
}
