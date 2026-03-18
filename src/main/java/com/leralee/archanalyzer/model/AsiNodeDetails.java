package com.leralee.archanalyzer.model;

/**
 * Декомпозиция ASI для одного узла графа.
 *
 * @param instability компонент нестабильности
 * @param cycle       компонент цикличности (участие в SCC > 1)
 * @param centrality  компонент центральности
 * @param coupling    компонент исходящей связанности (Ce)
 * @param riskScore   суммарный риск
 * @param asi         итоговый ASI узла
 */
public record AsiNodeDetails(
        AsiComponentDetails instability,
        AsiComponentDetails cycle,
        AsiComponentDetails centrality,
        AsiComponentDetails coupling,
        double riskScore,
        double asi
) {
}

