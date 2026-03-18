package com.leralee.archanalyzer.scoring;

import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.NodeMetrics;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AsiCalculatorTest {

    @Test
    void shouldCalculateAsiAndPenalizeRiskyNode() {
        Map<String, NodeMetrics> metrics = new LinkedHashMap<>();
        metrics.put("risk", new NodeMetrics(0, 10, 0, 10, 1.0, 1.0, 0.0));
        metrics.put("stable", new NodeMetrics(5, 0, 5, 0, 0.0, 0.0, 0.0));

        AsiWeights weights = new AsiWeights(0.3, 0.3, 0.2, 0.2);
        AsiCalculator.AsiComputation result = new AsiCalculator().compute(
                metrics,
                List.of(List.of("risk")),
                weights,
                AnalysisLevel.CLASS
        );

        double riskAsi = result.asiPerNode().get("risk");
        double stableAsi = result.asiPerNode().get("stable");

        assertTrue(riskAsi < stableAsi);
        assertTrue(result.overallAsi() >= 0.0 && result.overallAsi() <= 1.0);
        assertNotNull(result.explanation());
        assertNotNull(result.explanation().perNode().get("risk"));
        assertEquals(
                result.explanation().perNode().get("risk").riskScore(),
                result.explanation().perNode().get("risk").instability().contribution()
                        + result.explanation().perNode().get("risk").cycle().contribution()
                        + result.explanation().perNode().get("risk").centrality().contribution()
                        + result.explanation().perNode().get("risk").coupling().contribution(),
                1e-9
        );
    }
}
