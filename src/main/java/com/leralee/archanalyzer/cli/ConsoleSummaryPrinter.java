package com.leralee.archanalyzer.cli;

import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.NodeMetrics;
import com.leralee.archanalyzer.util.AsiInterpretationUtils;

import java.util.Comparator;
import java.util.Map;

/**
 * Печатает краткую сводку результата в консоль.
 */
public class ConsoleSummaryPrinter {

    public void print(AnalysisResult result) {
        System.out.println("=== Анализ архитектурной устойчивости ===");
        System.out.printf("Уровень анализа: %s%n", result.getAnalysisLevel().name().toLowerCase());
        System.out.printf("ASI (общий): %.4f%n", result.getOverallAsi());
        System.out.printf("Интерпретация ASI: %s (%s)%n",
                AsiInterpretationUtils.level(result.getOverallAsi()),
                AsiInterpretationUtils.scaleText());
        System.out.printf("Узлов: %d, ребер: %d, циклов (SCC>1): %d%n",
                result.getNodeCount(), result.getEdgeCount(), result.getCycleCount());

        System.out.println("Топ-5 рискованных узлов (минимальный ASI):");
        result.getAsiPerNode().entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(5)
                .forEach(e -> System.out.printf("- %s : %.4f%n", e.getKey(), e.getValue()));

        System.out.println("Топ-5 по исходящим связям:");
        result.getNodeMetrics().entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, NodeMetrics> e) -> e.getValue().getFanOut()).reversed())
                .limit(5)
                .forEach(e -> System.out.printf("- %s : %d%n", e.getKey(), e.getValue().getFanOut()));
    }
}
