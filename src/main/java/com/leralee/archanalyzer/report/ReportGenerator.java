package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.graph.GraphExporter;
import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.AnalysisResult;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;

import java.nio.file.Path;

/**
 * Координирует генерацию файлов отчета (HTML/JSON/DOT).
 */
public class ReportGenerator {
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

        Path jsonFile = reportDir.resolve("metrics.json");
        jsonReportWriter.write(result, jsonFile);

        Path artifactFile = reportDir.resolve("artifact.json");
        machineReadableReportWriter.write(result, artifactFile);

        Path dotFile = reportDir.resolve("graph.dot");
        graphExporter.exportDot(rebuildGraph(result), dotFile);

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
}
