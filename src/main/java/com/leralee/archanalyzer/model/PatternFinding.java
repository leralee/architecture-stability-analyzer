package com.leralee.archanalyzer.model;

import java.util.List;

/**
 * Описание найденной архитектурной проблемы.
 */
public class PatternFinding {
    private final PatternType type;
    private final String title;
    private final String severity;
    private final String description;
    private final List<String> nodes;
    private final String recommendation;

    public PatternFinding(
            PatternType type,
            String title,
            String severity,
            String description,
            List<String> nodes,
            String recommendation
    ) {
        this.type = type;
        this.title = title;
        this.severity = severity;
        this.description = description;
        this.nodes = List.copyOf(nodes);
        this.recommendation = recommendation;
    }

    public PatternType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getNodes() {
        return nodes;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
