package com.leralee.archanalyzer.cli;

import com.leralee.archanalyzer.model.CompareConfig;
import com.leralee.archanalyzer.model.OutputFormat;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Парсер CLI для compare-режима.
 */
public final class CompareCliOptions {
    private CompareCliOptions() {
    }

    public static boolean isCompareMode(String[] args) {
        if (args == null) {
            return false;
        }
        return Arrays.asList(args).contains("--compare-before") || Arrays.asList(args).contains("--compare-after");
    }

    public static CompareConfig parse(String[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException(usage());
        }

        Path before = null;
        Path after = null;
        Path out = null;
        Set<OutputFormat> formats = EnumSet.of(OutputFormat.HTML, OutputFormat.JSON);

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--compare-before" -> before = Path.of(nextValue(args, ++i, arg));
                case "--compare-after" -> after = Path.of(nextValue(args, ++i, arg));
                case "--out" -> out = Path.of(nextValue(args, ++i, arg));
                case "--format" -> formats = parseFormats(nextValue(args, ++i, arg));
                case "--help", "-h" -> throw new IllegalArgumentException(usage());
                default -> throw new IllegalArgumentException("Неизвестный аргумент в compare-режиме: " + arg + "\n" + usage());
            }
        }

        if (before == null || after == null || out == null) {
            throw new IllegalArgumentException("Для compare-режима обязательны --compare-before, --compare-after, --out\n" + usage());
        }

        return new CompareConfig(before.normalize(), after.normalize(), out.normalize(), formats);
    }

    private static Set<OutputFormat> parseFormats(String raw) {
        Set<OutputFormat> values = EnumSet.noneOf(OutputFormat.class);
        Arrays.stream(raw.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isBlank())
                .map(OutputFormat::fromCli)
                .forEach(values::add);

        if (values.isEmpty()) {
            throw new IllegalArgumentException("Параметр --format пустой");
        }
        return values;
    }

    private static String nextValue(String[] args, int index, String argName) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Ожидалось значение после " + argName);
        }
        return args[index];
    }

    public static String usage() {
        return """
                Compare-режим:
                  java -jar target/arch-analyzer.jar --compare-before <before-metrics.json> --compare-after <after-metrics.json> --out <dir>
                      [--format html,json]
                """;
    }
}
