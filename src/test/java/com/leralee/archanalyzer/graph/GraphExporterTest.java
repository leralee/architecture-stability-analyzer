package com.leralee.archanalyzer.graph;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldExportRiskyDotWithExpectedColors() throws Exception {
        Graph<String, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        graph.addVertex("cycle.A");
        graph.addVertex("cycle.B");
        graph.addVertex("hub.C");
        graph.addVertex("stable.D");

        DefaultEdge ab = graph.addEdge("cycle.A", "cycle.B");
        DefaultEdge ba = graph.addEdge("cycle.B", "cycle.A");
        graph.addEdge("hub.C", "cycle.A");
        graph.addEdge("stable.D", "hub.C");

        Set<String> cycleNodes = Set.of("cycle.A", "cycle.B");
        Set<String> hubNodes = Set.of("hub.C");
        Set<String> stableNodes = Set.of("stable.D");
        Set<DefaultEdge> cycleEdges = new HashSet<>();
        cycleEdges.add(ab);
        cycleEdges.add(ba);

        Path out = tempDir.resolve("graph-risky.dot");
        new GraphExporter().exportRiskyDot(graph, cycleNodes, hubNodes, stableNodes, cycleEdges, out);

        String dot = Files.readString(out);
        assertTrue(dot.contains("#dc2626"));
        assertTrue(dot.contains("#f59e0b"));
        assertTrue(dot.contains("#16a34a"));
        assertTrue(dot.contains("Риск-граф (циклы=красный, хабы=оранжевый, устойчивые=зеленый)"));
    }
}
