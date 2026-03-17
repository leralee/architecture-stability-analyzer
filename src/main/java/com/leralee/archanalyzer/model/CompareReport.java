package com.leralee.archanalyzer.model;

import java.time.Instant;
import java.util.List;

/**
 * Итог compare-анализа архитектурных состояний До/После.
 */
public record CompareReport(
        double asiBefore,
        double asiAfter,
        double asiDelta,
        int cyclesBefore,
        int cyclesAfter,
        int cyclesDelta,
        int riskyNodesBefore,
        int riskyNodesAfter,
        int riskyNodesDelta,
        double maxCentralityBefore,
        double maxCentralityAfter,
        double maxCentralityDelta,
        String topCentralNodeBefore,
        String topCentralNodeAfter,
        List<CompareRiskNode> topRiskBefore,
        List<CompareRiskNode> topRiskAfter,
        String conclusion,
        String explanation,
        Instant generatedAt
) {
}
