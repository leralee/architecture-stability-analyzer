package com.leralee.archanalyzer.model;

import com.leralee.archanalyzer.scoring.AsiWeights;

import java.util.Map;

/**
 * Полная декомпозиция расчета ASI для прозрачности отчета.
 *
 * @param configuredWeights весовые коэффициенты из конфигурации
 * @param normalizedWeights нормализованные веса, используемые в расчете
 * @param maxCentrality     максимум degree centrality по графу
 * @param maxCe             максимум Ce по графу
 * @param perNode           детализация по каждому узлу
 * @param overall           сводная детализация overall ASI
 */
public record AsiExplanation(
        AsiWeights configuredWeights,
        AsiWeights normalizedWeights,
        double maxCentrality,
        double maxCe,
        Map<String, AsiNodeDetails> perNode,
        AsiOverallDetails overall
) {
}

