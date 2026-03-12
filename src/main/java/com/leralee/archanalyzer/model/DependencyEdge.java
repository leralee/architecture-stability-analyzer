package com.leralee.archanalyzer.model;

/**
 * Ориентированное ребро зависимости в графе.
 */
public record DependencyEdge(String source, String target) {
}
