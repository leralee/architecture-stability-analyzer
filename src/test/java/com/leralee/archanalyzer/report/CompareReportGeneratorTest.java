package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.model.AnalysisSnapshot;
import com.leralee.archanalyzer.model.CompareReport;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompareReportGeneratorTest {

    @Test
    void shouldMarkArchitectureAsImprovedWhenAsiIncreases() {
        AnalysisSnapshot before = new AnalysisSnapshot(
                0.40,
                3,
                Map.of("a", 0.20, "b", 0.45, "c", 0.60),
                Map.of("a", 0.90, "b", 0.40, "c", 0.20),
                4,
                Map.of()
        );
        AnalysisSnapshot after = new AnalysisSnapshot(
                0.62,
                1,
                Map.of("a", 0.50, "b", 0.75, "c", 0.80),
                Map.of("a", 0.45, "b", 0.35, "c", 0.30),
                2,
                Map.of()
        );

        CompareReport report = new CompareReportGenerator().buildCompareReport(before, after);

        assertEquals("Архитектура улучшилась", report.conclusion());
        assertTrue(report.asiDelta() > 0);
        assertEquals(-2, report.cyclesDelta());
        assertEquals(-2, report.riskyNodesDelta());
        assertTrue(report.maxCentralityDelta() < 0);
        assertEquals("a", report.topCentralNodeBefore());
        assertEquals("a", report.topRiskBefore().get(0).node());
        assertEquals("a", report.topRiskAfter().get(0).node());
    }

    @Test
    void shouldMarkArchitectureAsDegradedWhenAsiDecreases() {
        AnalysisSnapshot before = new AnalysisSnapshot(
                0.70,
                1,
                Map.of("x", 0.70, "y", 0.80),
                Map.of("x", 0.25, "y", 0.30),
                1,
                Map.of()
        );
        AnalysisSnapshot after = new AnalysisSnapshot(
                0.51,
                3,
                Map.of("x", 0.20, "y", 0.51),
                Map.of("x", 0.55, "y", 0.20),
                3,
                Map.of()
        );

        CompareReport report = new CompareReportGenerator().buildCompareReport(before, after);

        assertEquals("Архитектура ухудшилась", report.conclusion());
        assertTrue(report.asiDelta() < 0);
        assertEquals(2, report.cyclesDelta());
        assertEquals(2, report.riskyNodesDelta());
        assertTrue(report.maxCentralityDelta() > 0);
        assertEquals("x", report.topCentralNodeAfter());
        assertEquals("x", report.topRiskAfter().get(0).node());
    }
}
