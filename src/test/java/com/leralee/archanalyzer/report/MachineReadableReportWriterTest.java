package com.leralee.archanalyzer.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.AsiComponentDetails;
import com.leralee.archanalyzer.model.AsiExplanation;
import com.leralee.archanalyzer.model.AsiNodeDetails;
import com.leralee.archanalyzer.model.AsiOverallDetails;
import com.leralee.archanalyzer.model.DependencyEdge;
import com.leralee.archanalyzer.model.NodeMetrics;
import com.leralee.archanalyzer.scoring.AsiWeights;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineReadableReportWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteMachineReadableArtifactWithRequiredSections() throws Exception {
        NodeMetrics nodeA = new NodeMetrics(1, 3, 1, 3, 0.75, 0.50, 0.0);
        nodeA.setAsi(0.42);
        NodeMetrics nodeB = new NodeMetrics(3, 0, 3, 0, 0.0, 0.30, 0.0);
        nodeB.setAsi(0.81);

        Map<String, NodeMetrics> metrics = new LinkedHashMap<>();
        metrics.put("a.NodeA", nodeA);
        metrics.put("b.NodeB", nodeB);

        Map<String, Double> asiPerNode = new LinkedHashMap<>();
        asiPerNode.put("a.NodeA", 0.42);
        asiPerNode.put("b.NodeB", 0.81);

        AsiWeights weights = new AsiWeights(0.3, 0.3, 0.2, 0.2);
        AsiExplanation explanation = new AsiExplanation(
                weights,
                weights.normalized(),
                0.5,
                3.0,
                Map.of(
                        "a.NodeA", new AsiNodeDetails(
                                new AsiComponentDetails(0.75, 0.75, 0.3, 0.225),
                                new AsiComponentDetails(1.0, 1.0, 0.3, 0.3),
                                new AsiComponentDetails(0.5, 1.0, 0.2, 0.2),
                                new AsiComponentDetails(3.0, 1.0, 0.2, 0.2),
                                0.925,
                                0.075
                        ),
                        "b.NodeB", new AsiNodeDetails(
                                new AsiComponentDetails(0.0, 0.0, 0.3, 0.0),
                                new AsiComponentDetails(0.0, 0.0, 0.3, 0.0),
                                new AsiComponentDetails(0.3, 0.6, 0.2, 0.12),
                                new AsiComponentDetails(0.0, 0.0, 0.2, 0.0),
                                0.12,
                                0.88
                        )
                ),
                new AsiOverallDetails(0.1125, 0.15, 0.16, 0.10, 0.5225, 0.615)
        );

        AnalysisResult result = new AnalysisResult(
                Map.of("project", "/tmp/demo"),
                AnalysisLevel.PACKAGE,
                2,
                1,
                1,
                0.615,
                metrics,
                asiPerNode,
                asiPerNode,
                List.of(List.of("a.NodeA", "b.NodeB")),
                List.of(),
                List.of(new DependencyEdge("a.NodeA", "b.NodeB")),
                weights,
                explanation,
                Instant.parse("2026-03-18T10:00:00Z")
        );

        Path output = tempDir.resolve("artifact.json");
        new MachineReadableReportWriter().write(result, output);

        JsonNode root = new ObjectMapper().readTree(output.toFile());
        assertTrue(root.has("summary"));
        assertTrue(root.has("metricsByNode"));
        assertTrue(root.has("normalizedMetricsByNode"));
        assertTrue(root.has("asiOverall"));
        assertTrue(root.has("asiByNode"));
        assertTrue(root.has("cycles"));
        assertTrue(root.has("detectedPatterns"));
        assertTrue(root.has("topRiskyNodes"));
        assertTrue(root.has("calculationMetadata"));
        assertEquals(0.615, root.path("asiOverall").asDouble(), 1e-9);
        assertEquals(1, root.path("cycles").path("count").asInt());
        assertTrue(root.path("topRiskyNodes").isArray());
        assertEquals("a.NodeA", root.path("topRiskyNodes").get(0).path("node").asText());
    }
}

