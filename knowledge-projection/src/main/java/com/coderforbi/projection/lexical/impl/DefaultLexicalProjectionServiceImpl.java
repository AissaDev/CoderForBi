package com.coderforbi.projection.lexical.impl;

import com.coderforbi.projection.domain.*;
import com.coderforbi.projection.lexical.*;

import java.text.Normalizer;
import java.util.*;

/** Produit une projection lexicale locale, déterministe et explicable. */
public final class DefaultLexicalProjectionServiceImpl implements LexicalProjectionService {
    /** {@inheritDoc} */
    @Override
    public List<LexicalProjection> project(ProjectionSourceDocument source) {
        List<LexicalProjection> result = new ArrayList<>();
        for (ProjectionSourceSection section : source.sections()) {
            String searchable = String.join(" ", source.title(), section.title(),
                    section.logicalPath(), section.content());
            String normalized = normalize(searchable);
            result.add(new LexicalProjection(
                    source.versionId() + ":lex:" + section.sectionId(),
                    source.documentId(), source.versionId(), section.sectionId(),
                    source.project(), source.domain(), source.permissions(), section.title(),
                    section.logicalPath(), section.content(), normalized,
                    termFrequencies(normalized), merge(source.metadata(), section.metadata())
            ));
        }
        return List.copyOf(result);
    }

    /** Normalise casse et accents tout en conservant les identifiants techniques. */
    public String normalize(String value) {
        String decomposed = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9_.#:/-]+", " ")
                .trim().replaceAll("\\s+", " ");
    }

    private Map<String, Integer> termFrequencies(String normalized) {
        Map<String, Integer> frequencies = new LinkedHashMap<>();
        if (!normalized.isBlank()) {
            for (String term : normalized.split(" ")) frequencies.merge(term, 1, Integer::sum);
        }
        return frequencies;
    }

    private Map<String, String> merge(Map<String, String> first, Map<String, String> second) {
        Map<String, String> result = new LinkedHashMap<>(first);
        result.putAll(second);
        return Map.copyOf(result);
    }
}
