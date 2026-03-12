package com.leralee.archanalyzer.model;

/**
 * Форматы, поддерживаемые генератором отчета.
 */
public enum OutputFormat {
    HTML,
    JSON;

    public static OutputFormat fromCli(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Формат не может быть null");
        }
        return switch (raw.trim().toLowerCase()) {
            case "html" -> HTML;
            case "json" -> JSON;
            default -> throw new IllegalArgumentException("Неподдерживаемый формат: " + raw);
        };
    }
}
