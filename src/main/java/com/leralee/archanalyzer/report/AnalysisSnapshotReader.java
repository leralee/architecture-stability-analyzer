package com.leralee.archanalyzer.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leralee.archanalyzer.model.AnalysisSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Читает минимальный snapshot из metrics.json.
 */
public class AnalysisSnapshotReader {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AnalysisSnapshot read(Path metricsFile) {
        if (!Files.exists(metricsFile)) {
            throw new IllegalArgumentException("Файл metrics.json не найден: " + metricsFile);
        }

        try {
            JsonNode root = objectMapper.readTree(metricsFile.toFile());
            double overallAsi = root.path("overallAsi").asDouble(0.0);
            int cycleCount = root.path("cycleCount").asInt(0);

            Map<String, Double> asiPerNode = new LinkedHashMap<>();
            JsonNode asiPerNodeNode = root.path("asiPerNode");
            asiPerNodeNode.fields().forEachRemaining(e -> asiPerNode.put(e.getKey(), e.getValue().asDouble()));

            Map<String, Double> degreeCentralityPerNode = new LinkedHashMap<>();
            JsonNode nodeMetricsNode = root.path("nodeMetrics");
            nodeMetricsNode.fields().forEachRemaining(e -> {
                JsonNode centralityNode = e.getValue().path("degreeCentrality");
                if (!centralityNode.isMissingNode()) {
                    degreeCentralityPerNode.put(e.getKey(), centralityNode.asDouble(0.0));
                }
            });

            int riskyNodesCount = extractRiskyNodesCount(root.path("patterns"));

            Map<String, Object> runParams = new LinkedHashMap<>();
            JsonNode runParamsNode = root.path("runParameters");
            runParamsNode.fields().forEachRemaining(e -> runParams.put(e.getKey(), e.getValue().asText()));

            return new AnalysisSnapshot(
                    overallAsi,
                    cycleCount,
                    asiPerNode,
                    degreeCentralityPerNode,
                    riskyNodesCount,
                    runParams
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось прочитать metrics.json: " + metricsFile, e);
        }
    }

    private int extractRiskyNodesCount(JsonNode patternsNode) {
        if (patternsNode == null || !patternsNode.isArray()) {
            return 0;
        }

        Map<String, Boolean> uniqueNodes = new LinkedHashMap<>();
        patternsNode.forEach(pattern -> {
            JsonNode nodes = pattern.path("nodes");
            if (nodes.isArray()) {
                nodes.forEach(node -> uniqueNodes.put(node.asText(), true));
            }
        });
        return uniqueNodes.size();
    }
}
