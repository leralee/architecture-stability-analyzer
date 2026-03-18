package com.leralee.archanalyzer.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.leralee.archanalyzer.model.AnalysisSnapshot;
import com.leralee.archanalyzer.model.CompareConfig;
import com.leralee.archanalyzer.model.CompareReport;
import com.leralee.archanalyzer.model.CompareRiskNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Генерирует compare-report по двум metrics.json (до/после).
 */
public class CompareReportGenerator {
    private static final double EPS = 1e-6;

    private final AnalysisSnapshotReader snapshotReader;
    private final CompareHtmlReportRenderer htmlRenderer;
    private final ObjectMapper objectMapper;

    public CompareReportGenerator() {
        this.snapshotReader = new AnalysisSnapshotReader();
        this.htmlRenderer = new CompareHtmlReportRenderer();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public CompareReport generate(CompareConfig config) {
        AnalysisSnapshot before = snapshotReader.read(config.getBeforeMetricsPath());
        AnalysisSnapshot after = snapshotReader.read(config.getAfterMetricsPath());

        CompareReport report = buildCompareReport(before, after);

        Path compareDir = config.getOutDir().resolve("compare-report");
        writeJson(report, compareDir.resolve("compare.json"));

        if (config.shouldGenerateHtml()) {
            htmlRenderer.render(report, compareDir.resolve("index.html"));
        }

        return report;
    }

    CompareReport buildCompareReport(AnalysisSnapshot before, AnalysisSnapshot after) {
        double asiDelta = after.overallAsi() - before.overallAsi();
        int cyclesDelta = after.cycleCount() - before.cycleCount();
        int riskyNodesDelta = after.riskyNodesCount() - before.riskyNodesCount();

        CentralitySnapshot beforeCentrality = centralitySnapshot(before.degreeCentralityPerNode());
        CentralitySnapshot afterCentrality = centralitySnapshot(after.degreeCentralityPerNode());
        double maxCentralityDelta = afterCentrality.maxCentrality() - beforeCentrality.maxCentrality();

        String conclusion;
        if (asiDelta > EPS) {
            conclusion = "Архитектура улучшилась";
        } else if (asiDelta < -EPS) {
            conclusion = "Архитектура ухудшилась";
        } else {
            conclusion = "Архитектура без значимых изменений";
        }

        String explanation = "ASI: %.4f -> %.4f (%+.4f); циклы: %d -> %d (%+d); рискованные узлы: %d -> %d (%+d); макс. центральность: %.4f -> %.4f (%+.4f).".formatted(
                before.overallAsi(),
                after.overallAsi(),
                asiDelta,
                before.cycleCount(),
                after.cycleCount(),
                cyclesDelta,
                before.riskyNodesCount(),
                after.riskyNodesCount(),
                riskyNodesDelta,
                beforeCentrality.maxCentrality(),
                afterCentrality.maxCentrality(),
                maxCentralityDelta
        );

        return new CompareReport(
                before.overallAsi(),
                after.overallAsi(),
                asiDelta,
                before.cycleCount(),
                after.cycleCount(),
                cyclesDelta,
                before.riskyNodesCount(),
                after.riskyNodesCount(),
                riskyNodesDelta,
                beforeCentrality.maxCentrality(),
                afterCentrality.maxCentrality(),
                maxCentralityDelta,
                beforeCentrality.nodeName(),
                afterCentrality.nodeName(),
                topRisk(before),
                topRisk(after),
                conclusion,
                explanation,
                Instant.now()
        );
    }

    private List<CompareRiskNode> topRisk(AnalysisSnapshot snapshot) {
        return snapshot.asiPerNode().entrySet().stream()
                .sorted(Comparator.comparingDouble(e -> e.getValue() == null ? 1.0 : e.getValue()))
                .limit(10)
                .map(e -> new CompareRiskNode(e.getKey(), e.getValue() == null ? 0.0 : e.getValue()))
                .toList();
    }

    private CentralitySnapshot centralitySnapshot(Map<String, Double> centralityPerNode) {
        if (centralityPerNode == null || centralityPerNode.isEmpty()) {
            return new CentralitySnapshot("<нет данных>", 0.0);
        }

        return centralityPerNode.entrySet().stream()
                .max(Comparator.comparingDouble(e -> e.getValue() == null ? 0.0 : e.getValue()))
                .map(e -> new CentralitySnapshot(e.getKey(), e.getValue() == null ? 0.0 : e.getValue()))
                .orElse(new CentralitySnapshot("<нет данных>", 0.0));
    }

    private void writeJson(CompareReport report, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            objectMapper.writeValue(outputFile.toFile(), report);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать compare JSON: " + outputFile, e);
        }
    }

    private record CentralitySnapshot(String nodeName, double maxCentrality) {
    }
}
