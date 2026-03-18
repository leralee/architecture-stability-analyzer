package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.graph.GraphExporter;
import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.PatternType;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Координирует генерацию файлов отчета (HTML/JSON/DOT).
 */
public class ReportGenerator {
    private static final double STABLE_ASI_THRESHOLD = 0.75;

    private final GraphExporter graphExporter;
    private final JsonReportWriter jsonReportWriter;
    private final MachineReadableReportWriter machineReadableReportWriter;
    private final HtmlReportRenderer htmlReportRenderer;

    public ReportGenerator(GraphExporter graphExporter) {
        this.graphExporter = graphExporter;
        this.jsonReportWriter = new JsonReportWriter();
        this.machineReadableReportWriter = new MachineReadableReportWriter();
        this.htmlReportRenderer = new HtmlReportRenderer();
    }

    public void generate(AnalysisResult result, AnalysisConfig config) {
        Path reportDir = config.getOutDir().resolve("report");
        Graph<String, DefaultEdge> graph = rebuildGraph(result);

        Path jsonFile = reportDir.resolve("metrics.json");
        jsonReportWriter.write(result, jsonFile);

        Path artifactFile = reportDir.resolve("artifact.json");
        machineReadableReportWriter.write(result, artifactFile);

        Path dotFile = reportDir.resolve("graph.dot");
        graphExporter.exportDot(graph, dotFile);

        Path riskyDotFile = reportDir.resolve("graph-risky.dot");
        graphExporter.exportRiskyDot(
                graph,
                findCycleNodes(result),
                findHubNodes(result),
                findStableNodes(result),
                findCycleEdges(graph, result),
                riskyDotFile
        );

        if (config.shouldGenerateHtml()) {
            Path htmlFile = reportDir.resolve("index.html");
            htmlReportRenderer.render(result, htmlFile);
        }
    }

    private Graph<String, DefaultEdge> rebuildGraph(AnalysisResult result) {
        Graph<String, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        result.getNodeMetrics().keySet().forEach(graph::addVertex);
        result.getEdges().forEach(edge -> {
            graph.addVertex(edge.source());
            graph.addVertex(edge.target());
            if (!edge.source().equals(edge.target())) {
                graph.addEdge(edge.source(), edge.target());
            }
        });
        return graph;
    }

    private Set<String> findCycleNodes(AnalysisResult result) {
        Set<String> cycleNodes = new HashSet<>();
        for (var scc : result.getStronglyConnectedComponents()) {
            if (scc.size() > 1) {
                cycleNodes.addAll(scc);
            }
        }
        return cycleNodes;
    }

    private Set<String> findHubNodes(AnalysisResult result) {
        Set<String> hubNodes = new HashSet<>();
        result.getPatterns().stream()
                .filter(pattern -> pattern.getType() == PatternType.HUB_DEPENDENCY)
                .forEach(pattern -> hubNodes.addAll(pattern.getNodes()));
        return hubNodes;
    }

    private Set<String> findPatternNodes(AnalysisResult result) {
        Set<String> patternNodes = new HashSet<>();
        result.getPatterns().forEach(pattern -> patternNodes.addAll(pattern.getNodes()));
        return patternNodes;
    }

    private Set<String> findStableNodes(AnalysisResult result) {
        Set<String> patternNodes = findPatternNodes(result);
        Set<String> cycleNodes = findCycleNodes(result);
        Set<String> hubNodes = findHubNodes(result);

        Set<String> stableNodes = new HashSet<>();
        result.getAsiPerNode().forEach((node, asi) -> {
            if (asi >= STABLE_ASI_THRESHOLD
                    && !patternNodes.contains(node)
                    && !cycleNodes.contains(node)
                    && !hubNodes.contains(node)) {
                stableNodes.add(node);
            }
        });
        return stableNodes;
    }

    private Set<DefaultEdge> findCycleEdges(Graph<String, DefaultEdge> graph, AnalysisResult result) {
        Map<String, Integer> nodeToSccId = new HashMap<>();
        int sccId = 0;
        for (var scc : result.getStronglyConnectedComponents()) {
            if (scc.size() > 1) {
                for (String node : scc) {
                    nodeToSccId.put(node, sccId);
                }
                sccId++;
            }
        }

        Set<DefaultEdge> cycleEdges = new HashSet<>();
        for (DefaultEdge edge : graph.edgeSet()) {
            String source = graph.getEdgeSource(edge);
            String target = graph.getEdgeTarget(edge);
            Integer sourceScc = nodeToSccId.get(source);
            Integer targetScc = nodeToSccId.get(target);
            if (sourceScc != null && sourceScc.equals(targetScc)) {
                cycleEdges.add(edge);
            }
        }
        return cycleEdges;
    }
}
