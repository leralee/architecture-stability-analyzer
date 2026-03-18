package com.leralee.archanalyzer;

import com.leralee.archanalyzer.cli.CliOptions;
import com.leralee.archanalyzer.cli.ConsoleSummaryPrinter;
import com.leralee.archanalyzer.cli.CompareCliOptions;
import com.leralee.archanalyzer.cli.CompareConsoleSummaryPrinter;
import com.leralee.archanalyzer.graph.DependencyGraphBuilder;
import com.leralee.archanalyzer.graph.GraphExporter;
import com.leralee.archanalyzer.metrics.MetricsCalculator;
import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.CompareConfig;
import com.leralee.archanalyzer.model.CompareReport;
import com.leralee.archanalyzer.model.DependencyEdge;
import com.leralee.archanalyzer.model.NodeMetrics;
import com.leralee.archanalyzer.model.ProjectDependencyData;
import com.leralee.archanalyzer.parser.JavaSourceParser;
import com.leralee.archanalyzer.patterns.PatternDetector;
import com.leralee.archanalyzer.report.CompareReportGenerator;
import com.leralee.archanalyzer.report.ReportGenerator;
import com.leralee.archanalyzer.scoring.AsiCalculator;
import com.leralee.archanalyzer.scoring.AsiConfigLoader;
import com.leralee.archanalyzer.scoring.AsiWeights;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Точка входа CLI-инструмента.
 */
public class ArchAnalyzerApplication {

    public static void main(String[] args) {
        try {
            Locale.setDefault(Locale.US);
            if (CompareCliOptions.isCompareMode(args)) {
                CompareConfig compareConfig = CompareCliOptions.parse(args);
                CompareReport compareReport = new CompareReportGenerator().generate(compareConfig);
                new CompareConsoleSummaryPrinter().print(compareReport);
                return;
            }

            AnalysisConfig config = CliOptions.parse(args);
            AnalysisResult result = run(config);
            new ConsoleSummaryPrinter().print(result);
            new ReportGenerator(new GraphExporter()).generate(result, config);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            if (!(e instanceof IllegalArgumentException)) {
                e.printStackTrace(System.err);
            }
            System.exit(1);
        }
    }

    static AnalysisResult run(AnalysisConfig config) {
        JavaSourceParser parser = new JavaSourceParser();
        ProjectDependencyData projectData = parser.parseProject(config);

        DependencyGraphBuilder graphBuilder = new DependencyGraphBuilder();
        Graph<String, DefaultEdge> classGraph = graphBuilder.buildClassGraph(projectData);
        Graph<String, DefaultEdge> analysisGraph = config.getLevel() == AnalysisLevel.PACKAGE
                ? graphBuilder.buildPackageGraph(classGraph)
                : classGraph;

        MetricsCalculator metricsCalculator = new MetricsCalculator();
        MetricsCalculator.MetricsComputation metricsComputation = metricsCalculator.calculate(analysisGraph);

        PatternDetector patternDetector = new PatternDetector();
        List<com.leralee.archanalyzer.model.PatternFinding> patterns =
                patternDetector.detect(metricsComputation.nodeMetrics(), metricsComputation.stronglyConnectedComponents());

        AsiWeights weights = new AsiConfigLoader().load(config.getAsiConfigPath());
        AsiCalculator.AsiComputation asiComputation = new AsiCalculator().compute(
                metricsComputation.nodeMetrics(),
                metricsComputation.stronglyConnectedComponents(),
                weights,
                config.getLevel()
        );

        List<DependencyEdge> edges = new ArrayList<>();
        for (DefaultEdge edge : analysisGraph.edgeSet()) {
            edges.add(new DependencyEdge(analysisGraph.getEdgeSource(edge), analysisGraph.getEdgeTarget(edge)));
        }

        Map<String, NodeMetrics> metrics = new LinkedHashMap<>(metricsComputation.nodeMetrics());
        Map<String, Double> asiPerNode = new LinkedHashMap<>(asiComputation.asiPerNode());
        Map<String, Double> asiPerPackage = config.getLevel() == AnalysisLevel.PACKAGE
                ? asiPerNode
                : aggregatePackageAsi(asiPerNode);

        return new AnalysisResult(
                config.toRunParams(),
                config.getLevel(),
                analysisGraph.vertexSet().size(),
                analysisGraph.edgeSet().size(),
                metricsComputation.stronglyConnectedComponents().size(),
                asiComputation.overallAsi(),
                metrics,
                asiPerNode,
                asiPerPackage,
                metricsComputation.stronglyConnectedComponents(),
                patterns,
                edges,
                weights,
                asiComputation.explanation(),
                Instant.now()
        );
    }

    private static Map<String, Double> aggregatePackageAsi(Map<String, Double> asiPerClass) {
        Map<String, List<Double>> grouped = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : asiPerClass.entrySet()) {
            String className = entry.getKey();
            int dot = className.lastIndexOf('.');
            String pkg = dot < 0 ? "<default>" : className.substring(0, dot);
            grouped.computeIfAbsent(pkg, ignored -> new ArrayList<>()).add(entry.getValue());
        }

        Map<String, Double> packageAsi = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> entry : grouped.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            packageAsi.put(entry.getKey(), avg);
        }
        return packageAsi;
    }
}
