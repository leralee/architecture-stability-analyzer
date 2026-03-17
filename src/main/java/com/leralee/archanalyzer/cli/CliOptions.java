package com.leralee.archanalyzer.cli;

import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.OutputFormat;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Парсер аргументов CLI.
 */
public final class CliOptions {
    private CliOptions() {
    }

    public static AnalysisConfig parse(String[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException(usage());
        }

        Path project = null;
        AnalysisLevel level = null;
        Path out = null;
        Set<OutputFormat> formats = EnumSet.of(OutputFormat.HTML, OutputFormat.JSON);
        Pattern exclude = null;
        int maxDepth = 64;
        boolean includeTests = false;
        Path asiConfig = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--project" -> project = Path.of(nextValue(args, ++i, arg));
                case "--level" -> level = AnalysisLevel.fromCli(nextValue(args, ++i, arg));
                case "--out" -> out = Path.of(nextValue(args, ++i, arg));
                case "--format" -> formats = parseFormats(nextValue(args, ++i, arg));
                case "--exclude" -> exclude = Pattern.compile(nextValue(args, ++i, arg));
                case "--max-depth" -> maxDepth = Integer.parseInt(nextValue(args, ++i, arg));
                case "--include-tests" -> includeTests = true;
                case "--asi-config" -> asiConfig = Path.of(nextValue(args, ++i, arg));
                case "--help", "-h" -> throw new IllegalArgumentException(usage());
                default -> throw new IllegalArgumentException("Неизвестный аргумент: " + arg + "\n" + usage());
            }
        }

        if (project == null || level == null || out == null) {
            throw new IllegalArgumentException("Обязательные параметры: --project, --level, --out\n" + usage());
        }
        if (maxDepth < 1) {
            throw new IllegalArgumentException("--max-depth должен быть >= 1");
        }

        return new AnalysisConfig(project.normalize(), level, out.normalize(), formats, exclude, maxDepth, includeTests, asiConfig);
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
                Анализ архитектуры:
                  java -jar target/arch-analyzer.jar --project <path> --level package|class --out <dir>
                      [--format html,json] [--exclude <regex>] [--max-depth N] [--include-tests] [--asi-config <path>]

                Compare-отчет (до/после):
                  java -jar target/arch-analyzer.jar --compare-before <before-metrics.json> --compare-after <after-metrics.json> --out <dir>
                      [--format html,json]
                """;
    }
}
