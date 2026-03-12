package com.leralee.archanalyzer.scoring;

import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.NodeMetrics;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Рассчитывает интегральный индекс архитектурной устойчивости (ASI).
 */
public class AsiCalculator {

    public AsiComputation compute(
            Map<String, NodeMetrics> metrics,
            List<List<String>> cycles,
            AsiWeights rawWeights,
            AnalysisLevel level
    ) {
        AsiWeights weights = rawWeights.normalized();

        Set<String> cyclicNodes = new HashSet<>();
        for (List<String> cycle : cycles) {
            cyclicNodes.addAll(cycle);
        }

        double maxCentrality = metrics.values().stream()
                .mapToDouble(NodeMetrics::getDegreeCentrality)
                .max()
                .orElse(0.0);
        double maxCe = metrics.values().stream()
                .mapToDouble(NodeMetrics::getCe)
                .max()
                .orElse(0.0);

        Map<String, Double> asiPerNode = new LinkedHashMap<>();
        List<Double> allAsi = new ArrayList<>();

        for (Map.Entry<String, NodeMetrics> entry : metrics.entrySet()) {
            String node = entry.getKey();
            NodeMetrics m = entry.getValue();

            double instabilityRisk = clamp01(m.getInstability());
            double cycleRisk = cyclicNodes.contains(node) ? 1.0 : 0.0;
            double centralityRisk = maxCentrality == 0.0 ? 0.0 : clamp01(m.getDegreeCentrality() / maxCentrality);
            double couplingRisk = maxCe == 0.0 ? 0.0 : clamp01(m.getCe() / maxCe);

            double riskScore =
                    weights.getInstability() * instabilityRisk
                            + weights.getCycles() * cycleRisk
                            + weights.getCentrality() * centralityRisk
                            + weights.getCoupling() * couplingRisk;

            double asi = clamp01(1.0 - riskScore);
            m.setAsi(asi);
            asiPerNode.put(node, asi);
            allAsi.add(asi);
        }

        double overall = allAsi.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return new AsiComputation(asiPerNode, overall, level.name());
    }

    private double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public record AsiComputation(
            Map<String, Double> asiPerNode,
            double overallAsi,
            String level
    ) {
    }
}
