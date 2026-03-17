package com.leralee.archanalyzer.parser;

import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.AnalysisLevel;
import com.leralee.archanalyzer.model.OutputFormat;
import com.leralee.archanalyzer.model.ProjectDependencyData;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JavaSourceParserTest {

    @Test
    void shouldParseVariantABadAndExtractDependencies() {
        AnalysisConfig config = new AnalysisConfig(
                Path.of("examples/architecture-variants/variant-a-bad"),
                AnalysisLevel.CLASS,
                Path.of("target/test-output"),
                EnumSet.of(OutputFormat.JSON),
                null,
                64,
                false,
                null
        );

        JavaSourceParser parser = new JavaSourceParser();
        ProjectDependencyData data = parser.parseProject(config);

        assertTrue(data.getClasses().size() >= 10);
        assertTrue(data.getDependencies().get("com.demo.service.HealthCheckService")
                .contains("com.demo.infra.ConnectionManager"));
        assertTrue(data.getDependencies().get("com.demo.infra.ConnectionManager")
                .contains("com.demo.service.BillingService"));
    }
}
