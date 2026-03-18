package com.leralee.archanalyzer.cli;

import com.leralee.archanalyzer.model.CompareReport;

/**
 * Краткая сводка compare-отчета в консоли.
 */
public class CompareConsoleSummaryPrinter {

    public void print(CompareReport report) {
        System.out.println("=== Сравнительный отчет архитектуры ===");
        System.out.printf("ASI до: %.4f, после: %.4f, дельта: %+.4f%n",
                report.asiBefore(), report.asiAfter(), report.asiDelta());
        System.out.printf("Циклы до: %d, после: %d, дельта: %+d%n",
                report.cyclesBefore(), report.cyclesAfter(), report.cyclesDelta());
        System.out.printf("Рискованные узлы до: %d, после: %d, дельта: %+d%n",
                report.riskyNodesBefore(), report.riskyNodesAfter(), report.riskyNodesDelta());
        System.out.printf("Макс. центральность до: %.4f (%s), после: %.4f (%s), дельта: %+.4f%n",
                report.maxCentralityBefore(), report.topCentralNodeBefore(),
                report.maxCentralityAfter(), report.topCentralNodeAfter(),
                report.maxCentralityDelta());
        System.out.println("Вывод: " + report.conclusion());
    }
}
