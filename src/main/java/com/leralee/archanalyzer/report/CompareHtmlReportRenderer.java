package com.leralee.archanalyzer.report;

import com.leralee.archanalyzer.model.CompareReport;
import com.leralee.archanalyzer.model.CompareRiskNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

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

        return """
                <!doctype html>
                <html lang="ru">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <title>Сравнительный отчет (До/После)</title>
                  <style>
                    :root {
                      --bg: #f5f7f6;
                      --panel: #ffffff;
                      --line: #d9dee4;
                      --text: #1f2933;
                      --accent: #0f766e;
                      --good: #166534;
                      --bad: #b91c1c;
                      --neutral: #92400e;
                    }
                    body { margin: 0; font-family: "IBM Plex Sans", "Segoe UI", sans-serif; background: var(--bg); color: var(--text); }
                    .container { max-width: 1100px; margin: 0 auto; padding: 28px; }
                    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 18px; }
                    .card { background: var(--panel); border: 1px solid var(--line); border-radius: 12px; padding: 14px; }
                    .metric { font-size: 30px; font-weight: 700; color: var(--accent); }
                    table { width: 100%%; border-collapse: collapse; }
                    th, td { border-bottom: 1px solid var(--line); padding: 8px; text-align: left; }
                    th { background: #eef2f6; }
                    .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
                    .conclusion { margin-top: 16px; border-left: 4px solid var(--neutral); padding-left: 10px; }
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
                    <div class="card"><div>ASI до</div><div class="metric">%.4f</div></div>
                    <div class="card"><div>ASI после</div><div class="metric">%.4f</div></div>
                    <div class="card"><div>Дельта ASI</div><div class="metric">%+.4f</div></div>
                    <div class="card"><div>Циклы до</div><div class="metric">%d</div></div>
                    <div class="card"><div>Циклы после</div><div class="metric">%d</div></div>
                    <div class="card"><div>Дельта циклов</div><div class="metric">%+d</div></div>
                    <div class="card"><div>Рискованные узлы до</div><div class="metric">%d</div></div>
                    <div class="card"><div>Рискованные узлы после</div><div class="metric">%d</div></div>
                    <div class="card"><div>Дельта рискованных узлов</div><div class="metric">%+d</div></div>
                    <div class="card"><div>Макс. центральность до</div><div class="metric">%.4f</div></div>
                    <div class="card"><div>Макс. центральность после</div><div class="metric">%.4f</div></div>
                    <div class="card"><div>Дельта макс. центральности</div><div class="metric">%+.4f</div></div>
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
                report.asiBefore(),
                report.asiAfter(),
                report.asiDelta(),
                report.cyclesBefore(),
                report.cyclesAfter(),
                report.cyclesDelta(),
                report.riskyNodesBefore(),
                report.riskyNodesAfter(),
                report.riskyNodesDelta(),
                report.maxCentralityBefore(),
                report.maxCentralityAfter(),
                report.maxCentralityDelta(),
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
        return nodes.stream()
                .map(n -> "<tr><td>%s</td><td>%.4f</td></tr>".formatted(escape(n.node()), n.asi()))
                .collect(Collectors.joining("\n"));
    }

    private String escape(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
