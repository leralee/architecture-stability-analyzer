package com.leralee.archanalyzer.metrics;

import com.leralee.archanalyzer.model.NodeMetrics;
import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.KosarajuStrongConnectivityInspector;
import org.jgrapht.alg.scoring.BetweennessCentrality;
import org.jgrapht.graph.DefaultEdge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Рассчитывает набор метрик графа на уровне выбранных узлов.
 */
public class MetricsCalculator {

    public MetricsComputation calculate(Graph<String, DefaultEdge> graph) {
        Map<String, Double> betweenness = new BetweennessCentrality<>(graph).getScores();
        Map<String, NodeMetrics> metrics = new LinkedHashMap<>();

        int nodeCount = graph.vertexSet().size();
        double centralityDenominator = nodeCount > 1 ? (2.0 * (nodeCount - 1)) : 1.0;

        List<String> vertices = graph.vertexSet().stream().sorted().toList();
        for (String node : vertices) {
            int fanIn = graph.inDegreeOf(node);
            int fanOut = graph.outDegreeOf(node);

            int ca = fanIn;
            int ce = fanOut;
            double instability = (ca + ce) == 0 ? 0.0 : ((double) ce) / (ca + ce);
            double degreeCentrality = (fanIn + fanOut) / centralityDenominator;
            double betweennessCentrality = betweenness.getOrDefault(node, 0.0);

            metrics.put(node, new NodeMetrics(
                    fanIn,
                    fanOut,
                    ca,
                    ce,
                    instability,
                    degreeCentrality,
                    betweennessCentrality
            ));
        }

        List<List<String>> sccs = findCycles(graph);
        return new MetricsComputation(metrics, sccs);
    }

    private List<List<String>> findCycles(Graph<String, DefaultEdge> graph) {
        KosarajuStrongConnectivityInspector<String, DefaultEdge> inspector =
                new KosarajuStrongConnectivityInspector<>(graph);

        List<Set<String>> stronglyConnectedSets = inspector.stronglyConnectedSets();
        List<List<String>> cycles = new ArrayList<>();
        for (Set<String> set : stronglyConnectedSets) {
            if (set.size() > 1) {
                List<String> sortedNodes = set.stream().sorted().toList();
                cycles.add(sortedNodes);
            }
        }
        cycles.sort((left, right) -> Integer.compare(right.size(), left.size()));
        return cycles;
    }

    public record MetricsComputation(
            Map<String, NodeMetrics> nodeMetrics,
            List<List<String>> stronglyConnectedComponents
    ) {
    }
}
