package com.leralee.archanalyzer.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.AsiExplanation;
import com.leralee.archanalyzer.util.AsiInterpretationUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Генерирует структурированный машиночитаемый JSON-артефакт для апробации и воспроизводимости.
 */
public class MachineReadableReportWriter {
    private static final String ASI_FORMULA =
            "ASI = 1 - (w_instability*R_instability + w_cycles*R_cycles + w_centrality*R_centrality + w_coupling*R_coupling)";

    private final ObjectMapper objectMapper;

    public MachineReadableReportWriter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void write(AnalysisResult result, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            objectMapper.writeValue(outputFile.toFile(), buildArtifact(result));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать машиночитаемый JSON-артефакт: " + outputFile, e);
        }
    }

    private Map<String, Object> buildArtifact(AnalysisResult result) {
        Map<String, Object> artifact = new LinkedHashMap<>();
        artifact.put("summary", buildSummary(result));
        artifact.put("metricsByNode", result.getNodeMetrics());
        artifact.put("normalizedMetricsByNode", buildNormalizedMetrics(result));
        artifact.put("asiOverall", result.getOverallAsi());
        artifact.put("asiByNode", result.getAsiPerNode());
        artifact.put("cycles", buildCycles(result));
        artifact.put("detectedPatterns", result.getPatterns());
        artifact.put("topRiskyNodes", buildTopRiskyNodes(result));
        artifact.put("calculationMetadata", buildCalculationMetadata(result));
        return artifact;
    }

    private Map<String, Object> buildSummary(AnalysisResult result) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("analysisLevel", result.getAnalysisLevel().name().toLowerCase(Locale.ROOT));
        summary.put("nodeCount", result.getNodeCount());
        summary.put("edgeCount", result.getEdgeCount());
        summary.put("cycleCount", result.getCycleCount());
        summary.put("patternCount", result.getPatterns().size());
        summary.put("asiOverall", result.getOverallAsi());
        summary.put("stabilityLevel", AsiInterpretationUtils.level(result.getOverallAsi()));
        summary.put("interpretationScale", AsiInterpretationUtils.scaleText());
        summary.put("generatedAt", result.getGeneratedAt());
        return summary;
    }

    private Object buildNormalizedMetrics(AnalysisResult result) {
        AsiExplanation explanation = result.getAsiExplanation();
        if (explanation == null) {
            return Map.of();
        }
        return explanation.perNode();
    }

    private Map<String, Object> buildCycles(AnalysisResult result) {
        Map<String, Object> cycles = new LinkedHashMap<>();
        cycles.put("count", result.getCycleCount());
        cycles.put("scc", result.getStronglyConnectedComponents());
        return cycles;
    }

    private List<Map<String, Object>> buildTopRiskyNodes(AnalysisResult result) {
        Map<String, Double> asiPerNode = result.getAsiPerNode();
        AsiExplanation explanation = result.getAsiExplanation();

        return asiPerNode.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("node", entry.getKey());
                    row.put("asi", entry.getValue());
                    double riskScore = explanation == null || explanation.perNode().get(entry.getKey()) == null
                            ? 1.0 - entry.getValue()
                            : explanation.perNode().get(entry.getKey()).riskScore();
                    row.put("riskScore", riskScore);
                    return row;
                })
                .toList();
    }

    private Map<String, Object> buildCalculationMetadata(AnalysisResult result) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("formula", ASI_FORMULA);
        metadata.put("runParameters", result.getRunParameters());
        metadata.put("weightsConfigured", result.getWeights());

        AsiExplanation explanation = result.getAsiExplanation();
        if (explanation != null) {
            metadata.put("weightsNormalized", explanation.normalizedWeights());
            metadata.put("normalizationContext", Map.of(
                    "maxCentrality", explanation.maxCentrality(),
                    "maxCe", explanation.maxCe()
            ));
            metadata.put("overallContribution", explanation.overall());
        } else {
            metadata.put("weightsNormalized", result.getWeights().normalized());
            metadata.put("normalizationContext", Map.of());
        }
        return metadata;
    }
}
