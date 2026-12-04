package com.coderforbi.ingestion.parser.impl;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.DocumentParser;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parseur léger de sources Java destiné à l'ingestion documentaire.
 *
 * <p>Le parseur extrait package, imports, types, méthodes et annotations. Une
 * analyse AST complète sera ajoutée à la projection symbolique DEVAI-011.</p>
 */
public final class JavaSourceDocumentParserImpl implements DocumentParser {
    private static final Pattern PACKAGE = Pattern.compile("^\\s*package\\s+([\\w.]+)\\s*;");
    private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([\\w.*]+)\\s*;");
    private static final Pattern TYPE = Pattern.compile(
            "^\\s*(?:public\\s+|protected\\s+|private\\s+|abstract\\s+|final\\s+|sealed\\s+|non-sealed\\s+)*"
                    + "(class|interface|record|enum)\\s+(\\w+)"
    );
    private static final Pattern METHOD = Pattern.compile(
            "^\\s*(?:public|protected|private)\\s+(?:static\\s+)?(?:final\\s+)?"
                    + "[\\w<>?\\[\\], .]+\\s+(\\w+)\\s*\\(([^)]*)\\)"
    );
    private static final Pattern ANNOTATION = Pattern.compile("^\\s*@([\\w.]+)");

    /** {@inheritDoc} */
    @Override
    public SourceFormat supportedFormat() {
        return SourceFormat.JAVA_SOURCE;
    }

    /** {@inheritDoc} */
    @Override
    public ParsedDocument parse(IngestionSource source) {
        String[] lines = source.content().split("\\R", -1);
        String packageName = "";
        List<String> imports = new ArrayList<>();
        List<ParsedSection> sections = new ArrayList<>();
        List<String> pendingAnnotations = new ArrayList<>();
        String primaryType = source.path().getFileName().toString().replaceFirst("\\.java$", "");
        int order = 0;

        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            Matcher packageMatcher = PACKAGE.matcher(line);
            Matcher importMatcher = IMPORT.matcher(line);
            Matcher annotationMatcher = ANNOTATION.matcher(line);
            Matcher typeMatcher = TYPE.matcher(line);
            Matcher methodMatcher = METHOD.matcher(line);

            if (packageMatcher.find()) {
                packageName = packageMatcher.group(1);
            } else if (importMatcher.find()) {
                imports.add(importMatcher.group(1));
            } else if (annotationMatcher.find()) {
                pendingAnnotations.add(annotationMatcher.group(1));
            } else if (typeMatcher.find()) {
                primaryType = typeMatcher.group(2);
                sections.add(section(
                        source,
                        "JAVA_TYPE",
                        typeMatcher.group(1) + " " + primaryType,
                        logicalPath(packageName, primaryType),
                        order++,
                        index + 1,
                        line,
                        Map.of(
                                "kind", typeMatcher.group(1),
                                "name", primaryType,
                                "annotations", String.join(",", pendingAnnotations)
                        )
                ));
                pendingAnnotations.clear();
            } else if (methodMatcher.find()) {
                String methodName = methodMatcher.group(1);
                sections.add(section(
                        source,
                        "JAVA_METHOD",
                        methodName + "(" + methodMatcher.group(2).trim() + ")",
                        logicalPath(packageName, primaryType) + "#" + methodName,
                        order++,
                        index + 1,
                        line,
                        Map.of(
                                "name", methodName,
                                "parameters", methodMatcher.group(2).trim(),
                                "annotations", String.join(",", pendingAnnotations)
                        )
                ));
                pendingAnnotations.clear();
            } else if (!line.isBlank() && !line.stripLeading().startsWith("//")) {
                pendingAnnotations.clear();
            }
        }

        Map<String, String> metadata = new LinkedHashMap<>(source.metadata());
        metadata.put("package", packageName);
        metadata.put("imports", String.join(",", imports));
        metadata.put("primaryType", primaryType);

        return new ParsedDocument(
                source.sourceId(),
                supportedFormat(),
                primaryType,
                "java",
                source.content(),
                sections,
                metadata
        );
    }

    private ParsedSection section(
            IngestionSource source,
            String type,
            String title,
            String path,
            int order,
            int lineNumber,
            String line,
            Map<String, String> metadata
    ) {
        return new ParsedSection(
                source.sourceId() + ":java:" + (order + 1),
                type,
                title,
                path,
                order,
                lineNumber,
                lineNumber,
                line.strip(),
                metadata,
                List.of()
        );
    }

    private String logicalPath(String packageName, String typeName) {
        return packageName.isBlank() ? typeName : packageName + "." + typeName;
    }
}
