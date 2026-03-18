package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.model.AnalysisResult;
import com.leralee.archanalyzer.model.NodeMetrics;
import com.leralee.archanalyzer.model.PatternFinding;
import com.leralee.archanalyzer.util.AsiInterpretationUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Формирует HTML-отчет для визуального анализа результатов.
 */
public class HtmlReportRenderer {

    public void render(AnalysisResult result, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            Files.writeString(outputFile, buildHtml(result));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать HTML-отчет: " + outputFile, e);
        }
    }

    private String buildHtml(AnalysisResult result) {
        String topFanOutRows = topBy(result.getNodeMetrics(), Comparator.comparingInt((Map.Entry<String, NodeMetrics> e) -> e.getValue().getFanOut()).reversed(), 10,
                (name, m) -> "<tr><td>%s</td><td>%d</td><td>%d</td></tr>".formatted(escape(name), m.getFanOut(), m.getFanIn()));

        String topCentralityRows = topBy(result.getNodeMetrics(), Comparator.comparingDouble((Map.Entry<String, NodeMetrics> e) -> e.getValue().getDegreeCentrality()).reversed(), 10,
                (name, m) -> "<tr><td>%s</td><td>%.4f</td><td>%.4f</td></tr>".formatted(escape(name), m.getDegreeCentrality(), m.getAsi()));

        String sccRows = result.getStronglyConnectedComponents().isEmpty()
                ? "<tr><td colspan=\"2\">Циклы не обнаружены</td></tr>"
                : result.getStronglyConnectedComponents().stream()
                .map(scc -> "<tr><td>%d</td><td>%s</td></tr>".formatted(scc.size(), escape(String.join(", ", scc))))
                .collect(Collectors.joining("\n"));

        List<Map.Entry<String, Double>> riskyTop = result.getAsiPerNode().entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(10)
                .toList();

        String riskyRows = IntStream.range(0, riskyTop.size())
                .mapToObj(i -> {
                    Map.Entry<String, Double> e = riskyTop.get(i);
                    String rowClass = i == 0 ? "risk-top-1" : i < 3 ? "risk-top-3" : "";
                    return "<tr class=\"%s\"><td>%s</td><td>%.4f</td></tr>"
                            .formatted(rowClass, escape(e.getKey()), e.getValue());
                })
                .collect(Collectors.joining("\n"));

        String patterns = result.getPatterns().isEmpty()
                ? "<p>Паттерны деградации не обнаружены.</p>"
                : result.getPatterns().stream().map(this::renderPatternCard).collect(Collectors.joining("\n"));

        String stabilityLevel = AsiInterpretationUtils.level(result.getOverallAsi());
        String stabilityScale = AsiInterpretationUtils.scaleText();
        String asiClass = switch (stabilityLevel) {
            case "высокая" -> "metric-positive";
            case "средняя" -> "metric-neutral";
            default -> "metric-negative";
        };

        return """
                <!doctype html>
                <html lang="ru">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <title>Отчет об архитектурной устойчивости</title>
                  <style>
                    :root {
                      --bg: #f6f8fa;
                      --panel: #ffffff;
                      --text: #1d252c;
                      --accent: #0f766e;
                      --positive: #15803d;
                      --negative: #b91c1c;
                      --neutral: #0f766e;
                      --warn: #b45309;
                      --danger: #b91c1c;
                      --line: #d6dbe0;
                    }
                    body {
                      margin: 0;
                      font-family: "IBM Plex Sans", "Segoe UI", sans-serif;
                      background: linear-gradient(180deg, #f8fafc 0%%, var(--bg) 100%%);
                      color: var(--text);
                    }
                    .container {
                      max-width: 1100px;
                      margin: 0 auto;
                      padding: 30px;
                    }
                    h1, h2 {
                      margin-top: 0;
                    }
                    .summary {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .card {
                      background: var(--panel);
                      border: 1px solid var(--line);
                      border-radius: 16px;
                      padding: 16px;
                      box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
                    }
                    .metric {
                      font-size: 34px;
                      font-weight: 800;
                      line-height: 1.05;
                      margin-top: 4px;
                      color: var(--accent);
                    }
                    .metric-positive { color: var(--positive); }
                    .metric-negative { color: var(--negative); }
                    .metric-neutral { color: var(--neutral); }
                    .metric-label {
                      color: #4b5563;
                      font-size: 14px;
                      margin-top: 6px;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th, td {
                      border-bottom: 1px solid var(--line);
                      text-align: left;
                      padding: 8px;
                      vertical-align: top;
                    }
                    th {
                      background: #f0f4f7;
                    }
                    tr.risk-top-1 td {
                      background: #fff3f3;
                    }
                    tr.risk-top-3 td {
                      background: #fff8ef;
                    }
                    .grid {
                      display: grid;
                      grid-template-columns: 1fr;
                      gap: 14px;
                    }
                    .pattern {
                      margin-bottom: 10px;
                      border-left: 4px solid var(--warn);
                      padding-left: 10px;
                    }
                    .pattern.high {
                      border-left-color: var(--danger);
                    }
                    .pattern.medium {
                      border-left-color: var(--warn);
                    }
                    code {
                      background: #eef2f6;
                      padding: 2px 4px;
                      border-radius: 4px;
                    }
                  </style>
                </head>
                <body>
                <div class="container">
                  <h1>Отчет анализатора архитектурной устойчивости</h1>
                  <p>Дата формирования: %s</p>
                  <p>Уровень анализа: <code>%s</code></p>

                  <section class="summary">
                    <div class="card">
                      <div>Интегральный индекс ASI</div>
                      <div class="metric %s">%.4f</div>
                      <div class="metric-label">Уровень: %s</div>
                    </div>
                    <div class="card"><div>Узлы</div><div class="metric">%d</div></div>
                    <div class="card"><div>Ребра</div><div class="metric">%d</div></div>
                    <div class="card"><div>Циклы</div><div class="metric">%d</div></div>
                    <div class="card"><div>Уровень устойчивости</div><div class="metric %s" style="font-size:26px;">%s</div></div>
                  </section>

                  <section class="card">
                    <h2>Интерпретация результата</h2>
                    <p><strong>Текущий уровень архитектурной устойчивости:</strong> %s</p>
                    <p><strong>Шкала:</strong> %s</p>
                  </section>

                  <section class="grid">
                    <div class="card">
                      <h2>Топ рискованных узлов</h2>
                      <table>
                        <thead><tr><th>Узел</th><th>ASI</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>

                    <div class="card">
                      <h2>Топ по исходящим связям</h2>
                      <table>
                        <thead><tr><th>Узел</th><th>Исходящие связи</th><th>Входящие связи</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>

                    <div class="card">
                      <h2>Топ по центральности</h2>
                      <table>
                        <thead><tr><th>Узел</th><th>Центральность</th><th>ASI</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>

                    <div class="card">
                      <h2>Сильно связанные компоненты (размер &gt; 1)</h2>
                      <table>
                        <thead><tr><th>Размер</th><th>Узлы</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>

                    <div class="card">
                      <h2>Обнаруженные паттерны деградации</h2>
                      %s
                    </div>
                  </section>
                </div>
                </body>
                </html>
                """.formatted(
                result.getGeneratedAt(),
                translateAnalysisLevel(result),
                asiClass,
                result.getOverallAsi(),
                escape(stabilityLevel),
                result.getNodeCount(),
                result.getEdgeCount(),
                result.getCycleCount(),
                asiClass,
                escape(stabilityLevel),
                escape(stabilityLevel),
                escape(stabilityScale),
                riskyRows,
                topFanOutRows,
                topCentralityRows,
                sccRows,
                patterns
        );
    }

    private String renderPatternCard(PatternFinding finding) {
        String nodes = finding.getNodes().isEmpty()
                ? ""
                : "<div><strong>Узлы:</strong> " + escape(String.join(", ", finding.getNodes())) + "</div>";

        return """
                <article class="pattern %s">
                  <h3>%s</h3>
                  <p>%s</p>
                  <p><strong>Критичность:</strong> %s</p>
                  %s
                  <p><strong>Рекомендация:</strong> %s</p>
                </article>
                """.formatted(
                escape(finding.getSeverity()),
                escape(finding.getTitle()),
                escape(finding.getDescription()),
                escape(translateSeverity(finding.getSeverity())),
                nodes,
                escape(finding.getRecommendation())
        );
    }

    private String translateAnalysisLevel(AnalysisResult result) {
        return switch (result.getAnalysisLevel()) {
            case PACKAGE -> "пакетный";
            case CLASS -> "классовый";
        };
    }

    private String translateSeverity(String severity) {
        return switch (severity) {
            case "high" -> "высокая";
            case "medium" -> "средняя";
            case "low" -> "низкая";
            default -> severity;
        };
    }

    private String topBy(
            Map<String, NodeMetrics> data,
            Comparator<Map.Entry<String, NodeMetrics>> comparator,
            int limit,
            RowRenderer renderer
    ) {
        return data.entrySet().stream()
                .sorted(comparator)
                .limit(limit)
                .map(entry -> renderer.render(entry.getKey(), entry.getValue()))
                .collect(Collectors.joining("\n"));
    }

    private String escape(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    @FunctionalInterface
    private interface RowRenderer {
        String render(String name, NodeMetrics metrics);
    }
}
