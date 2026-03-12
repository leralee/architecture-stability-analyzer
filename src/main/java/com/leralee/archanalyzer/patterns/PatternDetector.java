package com.leralee.archanalyzer.patterns;

import com.leralee.archanalyzer.model.NodeMetrics;
import com.leralee.archanalyzer.model.PatternFinding;
import com.leralee.archanalyzer.model.PatternType;
import com.leralee.archanalyzer.util.PercentileUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Выявляет паттерны архитектурной деградации на основе вычисленных метрик.
 */
public class PatternDetector {

    public List<PatternFinding> detect(Map<String, NodeMetrics> metrics, List<List<String>> cycles) {
        List<PatternFinding> findings = new ArrayList<>();

        for (List<String> cycle : cycles) {
            findings.add(new PatternFinding(
                    PatternType.CYCLIC_DEPENDENCY,
                    "Циклическая зависимость",
                    "high",
                    "Найдена сильно связанная компонента размером " + cycle.size() + ", что усиливает каскадные изменения.",
                    cycle,
                    "Разорвите цикл через выделение интерфейса/порта и перенос зависимостей в слой абстракций."
            ));
        }

        findings.addAll(findGodNodes(metrics));
        findings.addAll(findHubNodes(metrics));
        findings.addAll(findExcessiveCoupling(metrics));

        return findings;
    }

    private List<PatternFinding> findGodNodes(Map<String, NodeMetrics> metrics) {
        if (metrics.isEmpty()) {
            return List.of();
        }

        int topCount = Math.max(1, (int) Math.ceil(metrics.size() * 0.03));
        List<Map.Entry<String, NodeMetrics>> top = metrics.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, NodeMetrics> e) -> e.getValue().getFanOut())
                        .reversed())
                .limit(topCount)
                .toList();

        List<PatternFinding> findings = new ArrayList<>();
        for (Map.Entry<String, NodeMetrics> entry : top) {
            findings.add(new PatternFinding(
                    PatternType.GOD_NODE,
                    "Перегруженный пакет/класс",
                    "high",
                    "Узел имеет экстремально высокую исходящую степень=" + entry.getValue().getFanOut() + ", что указывает на концентрацию ответственности.",
                    List.of(entry.getKey()),
                    "Разделите узел на тематические модули и сократите число внешних зависимостей через фасады/интерфейсы."
            ));
        }
        return findings;
    }

    private List<PatternFinding> findHubNodes(Map<String, NodeMetrics> metrics) {
        if (metrics.isEmpty()) {
            return List.of();
        }

        List<Double> centralityValues = metrics.values().stream()
                .map(NodeMetrics::getDegreeCentrality)
                .toList();
        double p95 = PercentileUtils.percentile(centralityValues, 0.95);

        List<PatternFinding> findings = new ArrayList<>();
        for (Map.Entry<String, NodeMetrics> entry : metrics.entrySet()) {
            if (entry.getValue().getDegreeCentrality() >= p95 && entry.getValue().getDegreeCentrality() > 0) {
                findings.add(new PatternFinding(
                        PatternType.HUB_DEPENDENCY,
                        "Узел-хаб",
                        "medium",
                        "Высокая центральность узла (центральность="
                                + format(entry.getValue().getDegreeCentrality())
                                + ") относительно p95=" + format(p95) + ".",
                        List.of(entry.getKey()),
                        "Снизьте транзитивную связанность: выделите промежуточные сервисы или перенесите общие функции в стабильный модуль."
                ));
            }
        }
        return findings;
    }

    private List<PatternFinding> findExcessiveCoupling(Map<String, NodeMetrics> metrics) {
        if (metrics.isEmpty()) {
            return List.of();
        }

        List<Double> ceValues = metrics.values().stream()
                .map(m -> (double) m.getCe())
                .toList();
        double p95 = PercentileUtils.percentile(ceValues, 0.95);

        List<PatternFinding> findings = new ArrayList<>();
        for (Map.Entry<String, NodeMetrics> entry : metrics.entrySet()) {
            if (entry.getValue().getCe() >= p95 && entry.getValue().getCe() > 0) {
                findings.add(new PatternFinding(
                        PatternType.EXCESSIVE_COUPLING,
                        "Избыточная связанность",
                        "medium",
                        "Узел имеет высокую исходящую связанность (Ce=" + entry.getValue().getCe()
                                + "), превышающую адаптивный порог p95=" + format(p95) + ".",
                        List.of(entry.getKey()),
                        "Сократите число исходящих зависимостей: разбейте сценарии использования и внедрите явные порты/адаптеры."
                ));
            }
        }
        return findings;
    }

    private String format(double value) {
        return String.format("%.4f", value);
    }
}
