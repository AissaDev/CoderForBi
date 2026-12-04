package com.coderforbi.projection.symbolic.impl;

import com.coderforbi.projection.domain.*;
import com.coderforbi.projection.symbolic.*;

import java.util.*;

/** Convertit les sections Java, Maven et documentaires en symboles. */
public final class DefaultSymbolicProjectionServiceImpl implements SymbolicProjectionService {
    /** {@inheritDoc} */
    @Override
    public SymbolicProjectionResult project(ProjectionSourceDocument source) {
        List<SymbolProjection> symbols = new ArrayList<>();
        List<SymbolRelation> relations = new ArrayList<>();
        for (ProjectionSourceSection section : source.sections()) {
            SymbolKind kind = map(section.type());
            if (kind == null) continue;
            String name = section.metadata().getOrDefault("name", section.title());
            String qualified = section.logicalPath().isBlank() ? name : section.logicalPath();
            String id = source.versionId() + ":sym:" + section.sectionId();
            symbols.add(new SymbolProjection(id, source.documentId(), source.versionId(),
                    section.sectionId(), source.project(), source.domain(), source.permissions(),
                    kind, name, qualified, section.metadata()));
            relations.add(new SymbolRelation(id + ":declared", source.documentId(), id,
                    kind == SymbolKind.JAVA_METHOD ? SymbolRelationType.CONTAINS
                            : SymbolRelationType.DECLARES));
            if (kind == SymbolKind.MAVEN_DEPENDENCY) {
                relations.add(new SymbolRelation(id + ":dependency", id,
                        section.title(), SymbolRelationType.DEPENDS_ON));
            }
        }
        return new SymbolicProjectionResult(symbols, relations);
    }

    private SymbolKind map(String type) {
        return switch (type) {
            case "JAVA_TYPE" -> SymbolKind.JAVA_TYPE;
            case "JAVA_METHOD" -> SymbolKind.JAVA_METHOD;
            case "MAVEN_MODULE" -> SymbolKind.MAVEN_MODULE;
            case "MAVEN_DEPENDENCY" -> SymbolKind.MAVEN_DEPENDENCY;
            case "MAVEN_PLUGIN" -> SymbolKind.MAVEN_PLUGIN;
            case "MARKDOWN_SECTION", "MARKDOWN_DOCUMENT", "PLAIN_TEXT" -> SymbolKind.DOCUMENT_SECTION;
            case "BUSINESS_RULE" -> SymbolKind.BUSINESS_RULE;
            case "ACCEPTANCE_CRITERION" -> SymbolKind.ACCEPTANCE_CRITERION;
            default -> null;
        };
    }
}
