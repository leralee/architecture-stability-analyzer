package com.leralee.archanalyzer.metrics;

import com.leralee.archanalyzer.model.NodeMetrics;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricsCalculatorTest {

    @Test
    void shouldDetectCyclesViaScc() {
        Graph<String, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B");
        graph.addEdge("B", "A");
        graph.addEdge("B", "C");

        MetricsCalculator.MetricsComputation result = new MetricsCalculator().calculate(graph);
        assertEquals(1, result.stronglyConnectedComponents().size());
        assertEquals(2, result.stronglyConnectedComponents().get(0).size());
    }

    @Test
    void shouldCalculateInstability() {
        Graph<String, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B");

        MetricsCalculator.MetricsComputation result = new MetricsCalculator().calculate(graph);
        Map<String, NodeMetrics> metrics = result.nodeMetrics();

        assertEquals(1.0, metrics.get("A").getInstability(), 0.0001);
        assertEquals(0.0, metrics.get("B").getInstability(), 0.0001);
    }
}
