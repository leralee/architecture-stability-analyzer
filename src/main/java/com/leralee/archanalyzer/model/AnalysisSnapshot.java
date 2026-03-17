package com.leralee.archanalyzer.model;

import java.util.Map;

/**
 * Минимальный срез результатов анализа, достаточный для compare-режима.
 */
public record AnalysisSnapshot(
        double overallAsi,
        int cycleCount,
        Map<String, Double> asiPerNode,
        Map<String, Double> degreeCentralityPerNode,
        int riskyNodesCount,
        Map<String, Object> runParameters
) {
}
