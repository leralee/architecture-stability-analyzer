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

/**
 * Экспортирует граф в формат Graphviz DOT.
 */
public class GraphExporter {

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

    private String toDotId(String vertex) {
        return "v_" + Math.abs(vertex.hashCode());
    }
}
