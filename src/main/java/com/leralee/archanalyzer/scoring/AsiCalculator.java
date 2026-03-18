package com.leralee.archanalyzer.scoring;

import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.AsiComponentDetails;
import com.leralee.archanalyzer.model.AsiExplanation;
import com.leralee.archanalyzer.model.AsiNodeDetails;
import com.leralee.archanalyzer.model.AsiOverallDetails;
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
        Map<String, AsiNodeDetails> breakdownPerNode = new LinkedHashMap<>();
        List<Double> allAsi = new ArrayList<>();
        double totalInstabilityContribution = 0.0;
        double totalCycleContribution = 0.0;
        double totalCentralityContribution = 0.0;
        double totalCouplingContribution = 0.0;

        for (Map.Entry<String, NodeMetrics> entry : metrics.entrySet()) {
            String node = entry.getKey();
            NodeMetrics m = entry.getValue();

            double instabilityRaw = m.getInstability();
            double instabilityRisk = clamp01(instabilityRaw);
            double cycleRaw = cyclicNodes.contains(node) ? 1.0 : 0.0;
            double cycleRisk = cycleRaw;
            double centralityRaw = m.getDegreeCentrality();
            double centralityRisk = maxCentrality == 0.0 ? 0.0 : clamp01(centralityRaw / maxCentrality);
            double couplingRaw = m.getCe();
            double couplingRisk = maxCe == 0.0 ? 0.0 : clamp01(couplingRaw / maxCe);

            double instabilityContribution = weights.getInstability() * instabilityRisk;
            double cycleContribution = weights.getCycles() * cycleRisk;
            double centralityContribution = weights.getCentrality() * centralityRisk;
            double couplingContribution = weights.getCoupling() * couplingRisk;

            double riskScore =
                    instabilityContribution
                            + cycleContribution
                            + centralityContribution
                            + couplingContribution;

            double asi = clamp01(1.0 - riskScore);
            m.setAsi(asi);
            asiPerNode.put(node, asi);
            allAsi.add(asi);

            totalInstabilityContribution += instabilityContribution;
            totalCycleContribution += cycleContribution;
            totalCentralityContribution += centralityContribution;
            totalCouplingContribution += couplingContribution;

            breakdownPerNode.put(node, new AsiNodeDetails(
                    new AsiComponentDetails(instabilityRaw, instabilityRisk, weights.getInstability(), instabilityContribution),
                    new AsiComponentDetails(cycleRaw, cycleRisk, weights.getCycles(), cycleContribution),
                    new AsiComponentDetails(centralityRaw, centralityRisk, weights.getCentrality(), centralityContribution),
                    new AsiComponentDetails(couplingRaw, couplingRisk, weights.getCoupling(), couplingContribution),
                    riskScore,
                    asi
            ));
        }

        double overall = allAsi.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        int nodeCount = metrics.size();
        double avgInstabilityContribution = nodeCount == 0 ? 0.0 : totalInstabilityContribution / nodeCount;
        double avgCycleContribution = nodeCount == 0 ? 0.0 : totalCycleContribution / nodeCount;
        double avgCentralityContribution = nodeCount == 0 ? 0.0 : totalCentralityContribution / nodeCount;
        double avgCouplingContribution = nodeCount == 0 ? 0.0 : totalCouplingContribution / nodeCount;
        double avgRiskScore = avgInstabilityContribution + avgCycleContribution + avgCentralityContribution + avgCouplingContribution;

        AsiOverallDetails overallDetails = new AsiOverallDetails(
                avgInstabilityContribution,
                avgCycleContribution,
                avgCentralityContribution,
                avgCouplingContribution,
                avgRiskScore,
                overall
        );

        AsiExplanation explanation = new AsiExplanation(
                rawWeights,
                weights,
                maxCentrality,
                maxCe,
                breakdownPerNode,
                overallDetails
        );

        return new AsiComputation(asiPerNode, overall, level.name(), explanation);
    }

    private double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public record AsiComputation(
            Map<String, Double> asiPerNode,
            double overallAsi,
            String level,
            AsiExplanation explanation
    ) {
    }
}
