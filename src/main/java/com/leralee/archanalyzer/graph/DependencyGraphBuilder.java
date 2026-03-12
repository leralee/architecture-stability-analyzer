package com.leralee.archanalyzer.graph;

import com.leralee.archanalyzer.model.ProjectDependencyData;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;

/**
 * Строит граф зависимостей классов и агрегированный граф пакетов.
 */
public class DependencyGraphBuilder {

    public Graph<String, DefaultEdge> buildClassGraph(ProjectDependencyData projectData) {
        Graph<String, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        projectData.getClasses().forEach(graph::addVertex);

        projectData.getDependencies().forEach((source, targets) -> {
            graph.addVertex(source);
            for (String target : targets) {
                graph.addVertex(target);
                if (!source.equals(target)) {
                    graph.addEdge(source, target);
                }
            }
        });

        return graph;
    }

    public Graph<String, DefaultEdge> buildPackageGraph(Graph<String, DefaultEdge> classGraph) {
        Graph<String, DefaultEdge> packageGraph = new DefaultDirectedGraph<>(DefaultEdge.class);

        classGraph.vertexSet().forEach(className -> packageGraph.addVertex(extractPackage(className)));

        classGraph.edgeSet().forEach(edge -> {
            String sourceClass = classGraph.getEdgeSource(edge);
            String targetClass = classGraph.getEdgeTarget(edge);
            String sourcePackage = extractPackage(sourceClass);
            String targetPackage = extractPackage(targetClass);

            if (!sourcePackage.equals(targetPackage)) {
                packageGraph.addVertex(sourcePackage);
                packageGraph.addVertex(targetPackage);
                packageGraph.addEdge(sourcePackage, targetPackage);
            }
        });

        return packageGraph;
    }

    private String extractPackage(String className) {
        int lastDot = className.lastIndexOf('.');
        return lastDot > 0 ? className.substring(0, lastDot) : "<default>";
    }
}
