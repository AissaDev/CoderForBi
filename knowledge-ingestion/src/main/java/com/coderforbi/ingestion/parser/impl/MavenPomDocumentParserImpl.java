package com.coderforbi.ingestion.parser.impl;

import com.coderforbi.ingestion.domain.*;
import com.coderforbi.ingestion.exception.DocumentParsingException;
import com.coderforbi.ingestion.parser.DocumentParser;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;

/** Parse les coordonnées, propriétés, dépendances, plugins et modules d'un POM Maven. */
public final class MavenPomDocumentParserImpl implements DocumentParser {
    /** {@inheritDoc} */
    @Override
    public SourceFormat supportedFormat() {
        return SourceFormat.MAVEN_POM;
    }

    /** {@inheritDoc} */
    @Override
    public ParsedDocument parse(IngestionSource source) {
        try {
            Document document = secureFactory().newDocumentBuilder().parse(
                    new InputSource(new StringReader(source.content()))
            );
            Element project = document.getDocumentElement();
            String groupId = directText(project, "groupId");
            String artifactId = directText(project, "artifactId");
            String version = directText(project, "version");
            String coordinates = String.join(":", emptyAsUnknown(groupId),
                    emptyAsUnknown(artifactId), emptyAsUnknown(version));
            List<ParsedSection> sections = new ArrayList<>();
            int order = 0;

            sections.add(section(source, "MAVEN_COORDINATES", "Coordonnées Maven",
                    "project/coordinates", order++, coordinates,
                    Map.of("groupId", groupId, "artifactId", artifactId, "version", version)));

            for (Element dependency : descendants(project, "dependency")) {
                String dependencyGroup = directText(dependency, "groupId");
                String dependencyArtifact = directText(dependency, "artifactId");
                String dependencyVersion = directText(dependency, "version");
                String scope = directText(dependency, "scope");
                String title = dependencyGroup + ":" + dependencyArtifact;
                sections.add(section(source, "MAVEN_DEPENDENCY", title,
                        "project/dependencies/" + title, order++, dependency.getTextContent().strip(),
                        Map.of("groupId", dependencyGroup, "artifactId", dependencyArtifact,
                                "version", dependencyVersion, "scope", scope)));
            }

            for (Element plugin : descendants(project, "plugin")) {
                String pluginGroup = directText(plugin, "groupId");
                String pluginArtifact = directText(plugin, "artifactId");
                String title = (pluginGroup.isBlank() ? "org.apache.maven.plugins" : pluginGroup)
                        + ":" + pluginArtifact;
                sections.add(section(source, "MAVEN_PLUGIN", title,
                        "project/build/plugins/" + title, order++, plugin.getTextContent().strip(),
                        Map.of("groupId", pluginGroup, "artifactId", pluginArtifact,
                                "version", directText(plugin, "version"))));
            }

            for (Element module : descendants(project, "module")) {
                String moduleName = module.getTextContent().strip();
                sections.add(section(source, "MAVEN_MODULE", moduleName,
                        "project/modules/" + moduleName, order++, moduleName, Map.of()));
            }

            Map<String, String> metadata = new LinkedHashMap<>(source.metadata());
            metadata.put("groupId", groupId);
            metadata.put("artifactId", artifactId);
            metadata.put("version", version);

            return new ParsedDocument(source.sourceId(), supportedFormat(), artifactId,
                    "xml", source.content(), sections, metadata);
        } catch (Exception exception) {
            throw new DocumentParsingException("POM Maven invalide : " + source.path(), exception);
        }
    }

    private DocumentBuilderFactory secureFactory() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory;
    }

    private String directText(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int index = 0; index < children.getLength(); index++) {
            Node child = children.item(index);
            if (child instanceof Element element && localName(element).equals(tagName)) {
                return element.getTextContent().strip();
            }
        }
        return "";
    }

    private List<Element> descendants(Element parent, String tagName) {
        List<Element> result = new ArrayList<>();
        NodeList nodes = parent.getElementsByTagNameNS("*", tagName);
        for (int index = 0; index < nodes.getLength(); index++) {
            if (nodes.item(index) instanceof Element element) {
                result.add(element);
            }
        }
        if (result.isEmpty()) {
            NodeList fallback = parent.getElementsByTagName(tagName);
            for (int index = 0; index < fallback.getLength(); index++) {
                if (fallback.item(index) instanceof Element element) {
                    result.add(element);
                }
            }
        }
        return result;
    }

    private String localName(Element element) {
        return element.getLocalName() == null ? element.getTagName() : element.getLocalName();
    }

    private String emptyAsUnknown(String value) {
        return value.isBlank() ? "?" : value;
    }

    private ParsedSection section(IngestionSource source, String type, String title,
            String logicalPath, int order, String content, Map<String, String> metadata) {
        return new ParsedSection(source.sourceId() + ":pom:" + (order + 1), type, title,
                logicalPath, order, 1, Math.max(1, source.content().split("\\R", -1).length),
                content, metadata, List.of());
    }
}
