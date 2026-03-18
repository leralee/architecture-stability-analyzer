package com.leralee.archanalyzer.model;

/**
 * Сводная декомпозиция общего ASI по среднему вкладу компонентов.
 *
 * @param avgInstabilityContribution средний вклад instability
 * @param avgCycleContribution       средний вклад cycles
 * @param avgCentralityContribution  средний вклад centrality
 * @param avgCouplingContribution    средний вклад coupling
 * @param avgRiskScore               средний риск (сумма средних вкладов)
 * @param overallAsi                 итоговый ASI overall
 */
public record AsiOverallDetails(
        double avgInstabilityContribution,
        double avgCycleContribution,
        double avgCentralityContribution,
        double avgCouplingContribution,
        double avgRiskScore,
        double overallAsi
) {
}

