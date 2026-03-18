package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.model.CompareReport;
import com.leralee.archanalyzer.model.CompareRiskNode;
import com.leralee.archanalyzer.util.AsiInterpretationUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * HTML-рендер compare-отчета До/После.
 */
public class CompareHtmlReportRenderer {

    public void render(CompareReport report, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            Files.writeString(outputFile, buildHtml(report));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать compare HTML: " + outputFile, e);
        }
    }

    private String buildHtml(CompareReport report) {
        String beforeRows = renderRiskRows(report.topRiskBefore());
        String afterRows = renderRiskRows(report.topRiskAfter());

        String statusClass = report.asiDelta() > 0 ? "improved" : report.asiDelta() < 0 ? "degraded" : "neutral";
        String asiDeltaClass = deltaClass(report.asiDelta(), true);
        String cyclesDeltaClass = deltaClass(report.cyclesDelta(), false);
        String riskyDeltaClass = deltaClass(report.riskyNodesDelta(), false);
        String centralityDeltaClass = deltaClass(report.maxCentralityDelta(), false);

        String beforeLevel = AsiInterpretationUtils.level(report.asiBefore());
        String afterLevel = AsiInterpretationUtils.level(report.asiAfter());
        String beforeLevelClass = levelClass(beforeLevel);
        String afterLevelClass = levelClass(afterLevel);
        String scale = AsiInterpretationUtils.scaleText();

        return """
                <!doctype html>
                <html lang="ru">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <title>Сравнительный отчет (До/После)</title>
                  <style>
                    :root {
                      --bg: #f6f8fa;
                      --panel: #ffffff;
                      --line: #d9dee4;
                      --text: #1f2933;
                      --accent: #0f766e;
                      --good: #15803d;
                      --bad: #b91c1c;
                      --neutral: #0f766e;
                    }
                    body {
                      margin: 0;
                      font-family: "IBM Plex Sans", "Segoe UI", sans-serif;
                      background: linear-gradient(180deg, #fbfcfd 0%%, var(--bg) 100%%);
                      color: var(--text);
                    }
                    .container { max-width: 1100px; margin: 0 auto; padding: 28px; }
                    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 18px; }
                    .card {
                      background: var(--panel);
                      border: 1px solid var(--line);
                      border-radius: 16px;
                      padding: 16px;
                      box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
                    }
                    .metric-label {
                      font-size: 14px;
                      color: #4b5563;
                    }
                    .metric {
                      font-size: 34px;
                      line-height: 1.08;
                      font-weight: 800;
                      margin-top: 6px;
                      color: var(--accent);
                    }
                    .metric-sub {
                      margin-top: 6px;
                      font-size: 14px;
                      color: #4b5563;
                    }
                    .value-positive { color: var(--good); }
                    .value-negative { color: var(--bad); }
                    .value-neutral { color: var(--neutral); }
                    table { width: 100%%; border-collapse: collapse; }
                    th, td { border-bottom: 1px solid var(--line); padding: 8px; text-align: left; }
                    th { background: #eef2f6; }
                    tr.risk-top-1 td { background: #fff3f3; }
                    tr.risk-top-3 td { background: #fff8ef; }
                    .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
                    .conclusion {
                      margin-top: 16px;
                      border-left: 4px solid var(--neutral);
                      padding-left: 10px;
                    }
                    .conclusion.improved { border-left-color: var(--good); }
                    .conclusion.degraded { border-left-color: var(--bad); }
                    @media (max-width: 900px) { .grid { grid-template-columns: 1fr; } }
                  </style>
                </head>
                <body>
                <div class="container">
                  <h1>Сравнительный отчет архитектуры (До/После)</h1>
                  <p>Сформирован: %s</p>

                  <section class="cards">
                    <div class="card">
                      <div class="metric-label">ASI до</div>
                      <div class="metric %s">%.4f</div>
                      <div class="metric-sub">Уровень: %s</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">ASI после</div>
                      <div class="metric %s">%.4f</div>
                      <div class="metric-sub">Уровень: %s</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Дельта ASI</div>
                      <div class="metric %s">%+.4f</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Циклы до</div>
                      <div class="metric">%d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Циклы после</div>
                      <div class="metric">%d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Дельта циклов</div>
                      <div class="metric %s">%+d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Рискованные узлы до</div>
                      <div class="metric">%d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Рискованные узлы после</div>
                      <div class="metric">%d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Дельта рискованных узлов</div>
                      <div class="metric %s">%+d</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Макс. центральность до</div>
                      <div class="metric">%.4f</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Макс. центральность после</div>
                      <div class="metric">%.4f</div>
                    </div>
                    <div class="card">
                      <div class="metric-label">Дельта макс. центральности</div>
                      <div class="metric %s">%+.4f</div>
                    </div>
                  </section>

                  <section class="card">
                    <h2>Интерпретация ASI</h2>
                    <p><strong>Текущий уровень устойчивости (после):</strong> <span class="%s">%s</span></p>
                    <p><strong>До:</strong> %s</p>
                    <p><strong>После:</strong> %s</p>
                    <p><strong>Шкала:</strong> %s</p>
                  </section>

                  <section class="card">
                    <h2>Центральные узлы</h2>
                    <p>До: <strong>%s</strong> (%.4f)</p>
                    <p>После: <strong>%s</strong> (%.4f)</p>
                  </section>

                  <section class="grid">
                    <div class="card">
                      <h2>Топ рискованных узлов (до)</h2>
                      <table>
                        <thead><tr><th>Узел</th><th>ASI</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>

                    <div class="card">
                      <h2>Топ рискованных узлов (после)</h2>
                      <table>
                        <thead><tr><th>Узел</th><th>ASI</th></tr></thead>
                        <tbody>%s</tbody>
                      </table>
                    </div>
                  </section>

                  <section class="conclusion %s">
                    <h2>Итог</h2>
                    <p><strong>%s</strong></p>
                    <p>%s</p>
                  </section>
                </div>
                </body>
                </html>
                """.formatted(
                report.generatedAt(),
                beforeLevelClass,
                report.asiBefore(),
                escape(beforeLevel),
                afterLevelClass,
                report.asiAfter(),
                escape(afterLevel),
                asiDeltaClass,
                report.asiDelta(),
                report.cyclesBefore(),
                report.cyclesAfter(),
                cyclesDeltaClass,
                report.cyclesDelta(),
                report.riskyNodesBefore(),
                report.riskyNodesAfter(),
                riskyDeltaClass,
                report.riskyNodesDelta(),
                report.maxCentralityBefore(),
                report.maxCentralityAfter(),
                centralityDeltaClass,
                report.maxCentralityDelta(),
                afterLevelClass,
                escape(afterLevel),
                escape(beforeLevel),
                escape(afterLevel),
                escape(scale),
                escape(report.topCentralNodeBefore()),
                report.maxCentralityBefore(),
                escape(report.topCentralNodeAfter()),
                report.maxCentralityAfter(),
                beforeRows,
                afterRows,
                statusClass,
                report.conclusion(),
                report.explanation()
        );
    }

    private String renderRiskRows(List<CompareRiskNode> nodes) {
        if (nodes.isEmpty()) {
            return "<tr><td colspan=\"2\">Нет данных</td></tr>";
        }
        return IntStream.range(0, nodes.size())
                .mapToObj(i -> {
                    CompareRiskNode node = nodes.get(i);
                    String rowClass = i == 0 ? "risk-top-1" : i < 3 ? "risk-top-3" : "";
                    return "<tr class=\"%s\"><td>%s</td><td>%.4f</td></tr>"
                            .formatted(rowClass, escape(node.node()), node.asi());
                })
                .collect(Collectors.joining("\n"));
    }

    private String levelClass(String level) {
        return switch (level) {
            case "высокая" -> "value-positive";
            case "средняя" -> "value-neutral";
            default -> "value-negative";
        };
    }

    private String deltaClass(double delta, boolean positiveIfIncrease) {
        if (Math.abs(delta) < 1e-9) {
            return "value-neutral";
        }
        boolean improves = positiveIfIncrease ? delta > 0 : delta < 0;
        return improves ? "value-positive" : "value-negative";
    }

    private String escape(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
