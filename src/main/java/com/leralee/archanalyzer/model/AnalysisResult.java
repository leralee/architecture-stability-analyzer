package com.leralee.archanalyzer.model;

import com.leralee.archanalyzer.scoring.AsiWeights;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Итог анализа: метрики, паттерны, индекс устойчивости и параметры запуска.
 */
public class AnalysisResult {
    private final Map<String, Object> runParameters;
    private final AnalysisLevel analysisLevel;
    private final int nodeCount;
    private final int edgeCount;
    private final int cycleCount;
    private final double overallAsi;
    private final Map<String, NodeMetrics> nodeMetrics;
    private final Map<String, Double> asiPerNode;
    private final Map<String, Double> asiPerPackage;
    private final List<List<String>> stronglyConnectedComponents;
    private final List<PatternFinding> patterns;
    private final List<DependencyEdge> edges;
    private final AsiWeights weights;
    private final AsiExplanation asiExplanation;
    private final Instant generatedAt;

    public AnalysisResult(
            Map<String, Object> runParameters,
            AnalysisLevel analysisLevel,
            int nodeCount,
            int edgeCount,
            int cycleCount,
            double overallAsi,
            Map<String, NodeMetrics> nodeMetrics,
            Map<String, Double> asiPerNode,
            Map<String, Double> asiPerPackage,
            List<List<String>> stronglyConnectedComponents,
            List<PatternFinding> patterns,
            List<DependencyEdge> edges,
            AsiWeights weights,
            AsiExplanation asiExplanation,
            Instant generatedAt
    ) {
        this.runParameters = runParameters;
        this.analysisLevel = analysisLevel;
        this.nodeCount = nodeCount;
        this.edgeCount = edgeCount;
        this.cycleCount = cycleCount;
        this.overallAsi = overallAsi;
        this.nodeMetrics = nodeMetrics;
        this.asiPerNode = asiPerNode;
        this.asiPerPackage = asiPerPackage;
        this.stronglyConnectedComponents = stronglyConnectedComponents;
        this.patterns = patterns;
        this.edges = edges;
        this.weights = weights;
        this.asiExplanation = asiExplanation;
        this.generatedAt = generatedAt;
    }

    public Map<String, Object> getRunParameters() {
        return runParameters;
    }

    public AnalysisLevel getAnalysisLevel() {
        return analysisLevel;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public int getEdgeCount() {
        return edgeCount;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    public double getOverallAsi() {
        return overallAsi;
    }

    public Map<String, NodeMetrics> getNodeMetrics() {
        return nodeMetrics;
    }

    public Map<String, Double> getAsiPerNode() {
        return asiPerNode;
    }

    public Map<String, Double> getAsiPerPackage() {
        return asiPerPackage;
    }

    public List<List<String>> getStronglyConnectedComponents() {
        return stronglyConnectedComponents;
    }

    public List<PatternFinding> getPatterns() {
        return patterns;
    }

    public List<DependencyEdge> getEdges() {
        return edges;
    }

    public AsiWeights getWeights() {
        return weights;
    }

    public AsiExplanation getAsiExplanation() {
        return asiExplanation;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
