package com.leralee.archanalyzer.graph;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.nio.Attribute;
import org.jgrapht.nio.DefaultAttribute;
import org.jgrapht.nio.dot.DOTExporter;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Экспортирует граф в формат Graphviz DOT.
 */
public class GraphExporter {
    private static final String CYCLE_COLOR = "#dc2626";
    private static final String HUB_COLOR = "#f59e0b";
    private static final String STABLE_COLOR = "#16a34a";
    private static final String NEUTRAL_COLOR = "#9ca3af";

    public void exportDot(Graph<String, DefaultEdge> graph, Path targetFile) {
        try {
            Files.createDirectories(targetFile.getParent());
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать директорию для DOT", e);
        }

        DOTExporter<String, DefaultEdge> exporter = new DOTExporter<>(this::toDotId);
        exporter.setVertexAttributeProvider(vertex -> {
            Map<String, Attribute> attrs = new LinkedHashMap<>();
            attrs.put("label", DefaultAttribute.createAttribute(vertex));
            return attrs;
        });

        try (Writer writer = Files.newBufferedWriter(targetFile)) {
            exporter.exportGraph(graph, writer);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить DOT: " + targetFile, e);
        }
    }

    public void exportRiskyDot(
            Graph<String, DefaultEdge> graph,
            Set<String> cycleNodes,
            Set<String> hubNodes,
            Set<String> stableNodes,
            Set<DefaultEdge> cycleEdges,
            Path targetFile
    ) {
        try {
            Files.createDirectories(targetFile.getParent());
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать директорию для risky DOT", e);
        }

        DOTExporter<String, DefaultEdge> exporter = new DOTExporter<>(this::toDotId);
        exporter.setGraphAttributeProvider(() -> {
            Map<String, Attribute> attrs = new LinkedHashMap<>();
            attrs.put("rankdir", DefaultAttribute.createAttribute("LR"));
            // В graph-level атрибутах DOT-экспортера безопаснее явно передавать quoted-string.
            attrs.put("label", DefaultAttribute.createAttribute(
                    "\"Риск-граф (циклы=красный, хабы=оранжевый, устойчивые=зеленый)\""));
            attrs.put("labelloc", DefaultAttribute.createAttribute("t"));
            return attrs;
        });
        exporter.setVertexAttributeProvider(vertex -> {
            Map<String, Attribute> attrs = new LinkedHashMap<>();
            attrs.put("label", DefaultAttribute.createAttribute(vertex));
            attrs.put("style", DefaultAttribute.createAttribute("filled"));
            attrs.put("color", DefaultAttribute.createAttribute(NEUTRAL_COLOR));
            attrs.put("fillcolor", DefaultAttribute.createAttribute("#f3f4f6"));

            if (cycleNodes.contains(vertex)) {
                attrs.put("color", DefaultAttribute.createAttribute(CYCLE_COLOR));
                attrs.put("fillcolor", DefaultAttribute.createAttribute("#fee2e2"));
                attrs.put("penwidth", DefaultAttribute.createAttribute("2.2"));
            } else if (hubNodes.contains(vertex)) {
                attrs.put("color", DefaultAttribute.createAttribute(HUB_COLOR));
                attrs.put("fillcolor", DefaultAttribute.createAttribute("#fef3c7"));
                attrs.put("penwidth", DefaultAttribute.createAttribute("2.0"));
            } else if (stableNodes.contains(vertex)) {
                attrs.put("color", DefaultAttribute.createAttribute(STABLE_COLOR));
                attrs.put("fillcolor", DefaultAttribute.createAttribute("#dcfce7"));
                attrs.put("penwidth", DefaultAttribute.createAttribute("2.0"));
            }
            return attrs;
        });
        exporter.setEdgeAttributeProvider(edge -> {
            Map<String, Attribute> attrs = new LinkedHashMap<>();
            attrs.put("color", DefaultAttribute.createAttribute("#94a3b8"));
            if (cycleEdges.contains(edge)) {
                attrs.put("color", DefaultAttribute.createAttribute(CYCLE_COLOR));
                attrs.put("penwidth", DefaultAttribute.createAttribute("2.0"));
            }
            return attrs;
        });

        try (Writer writer = Files.newBufferedWriter(targetFile)) {
            exporter.exportGraph(graph, writer);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить risky DOT: " + targetFile, e);
        }
    }

    private String toDotId(String vertex) {
        return "v_" + Math.abs(vertex.hashCode());
    }
}
