package com.leralee.archanalyzer.model;

/**
 * Уровень анализа графа зависимостей.
 */
public enum AnalysisLevel {
    PACKAGE,
    CLASS;

    public static AnalysisLevel fromCli(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Параметр --level обязателен (package|class)");
        }
        return switch (raw.trim().toLowerCase()) {
            case "package" -> PACKAGE;
            case "class" -> CLASS;
            default -> throw new IllegalArgumentException("Неверный уровень анализа: " + raw);
        };
    }
}
