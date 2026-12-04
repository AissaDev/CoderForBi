package com.coderforbi.ingestion.parser.impl;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.parser.DocumentParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parse les titres Markdown en sections hiérarchiquement adressables. */
public final class MarkdownDocumentParserImpl implements DocumentParser {
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.+?)\\s*$");

    /** {@inheritDoc} */
    @Override
    public SourceFormat supportedFormat() {
        return SourceFormat.MARKDOWN;
    }

    /** {@inheritDoc} */
    @Override
    public ParsedDocument parse(IngestionSource source) {
        String[] lines = source.content().split("\\R", -1);
        List<Heading> headings = new ArrayList<>();
        for (int index = 0; index < lines.length; index++) {
            Matcher matcher = HEADING.matcher(lines[index]);
            if (matcher.matches()) {
                headings.add(new Heading(index + 1, matcher.group(1).length(), matcher.group(2).trim()));
            }
        }

        String title = headings.stream()
                .filter(heading -> heading.level == 1)
                .map(heading -> heading.title)
                .findFirst()
                .orElse(source.metadata().getOrDefault(
                        "title",
                        source.path().getFileName().toString()
                ));

        List<ParsedSection> sections = new ArrayList<>();
        List<String> hierarchy = new ArrayList<>();
        for (int index = 0; index < headings.size(); index++) {
            Heading heading = headings.get(index);
            while (hierarchy.size() >= heading.level) {
                hierarchy.remove(hierarchy.size() - 1);
            }
            while (hierarchy.size() < heading.level - 1) {
                hierarchy.add("");
            }
            hierarchy.add(heading.title);
            int endLine = index + 1 < headings.size()
                    ? headings.get(index + 1).line - 1
                    : Math.max(1, lines.length);
            String content = joinLines(lines, heading.line, endLine);
            sections.add(new ParsedSection(
                    source.sourceId() + ":md:" + (index + 1),
                    "MARKDOWN_SECTION",
                    heading.title,
                    hierarchy.stream().filter(value -> !value.isBlank()).reduce(
                            (left, right) -> left + " / " + right
                    ).orElse(heading.title),
                    index,
                    heading.line,
                    endLine,
                    content,
                    Map.of("level", String.valueOf(heading.level)),
                    List.of()
            ));
        }

        if (sections.isEmpty()) {
            sections.add(new ParsedSection(
                    source.sourceId() + ":md:root",
                    "MARKDOWN_DOCUMENT",
                    title,
                    title,
                    0,
                    1,
                    Math.max(1, lines.length),
                    source.content(),
                    Map.of("level", "0"),
                    List.of()
            ));
        }

        return new ParsedDocument(
                source.sourceId(),
                supportedFormat(),
                title,
                "markdown",
                source.content(),
                sections,
                source.metadata()
        );
    }

    private String joinLines(String[] lines, int startLine, int endLine) {
        StringBuilder result = new StringBuilder();
        for (int line = startLine; line <= endLine; line++) {
            if (line > startLine) {
                result.append('\n');
            }
            result.append(lines[line - 1]);
        }
        return result.toString();
    }

    private record Heading(int line, int level, String title) {
    }
}
