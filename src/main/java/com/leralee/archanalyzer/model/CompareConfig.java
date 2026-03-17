package com.leralee.archanalyzer.model;

import java.nio.file.Path;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Параметры запуска compare-отчета.
 */
public class CompareConfig {
    private final Path beforeMetricsPath;
    private final Path afterMetricsPath;
    private final Path outDir;
    private final Set<OutputFormat> formats;

    public CompareConfig(Path beforeMetricsPath, Path afterMetricsPath, Path outDir, Set<OutputFormat> formats) {
        this.beforeMetricsPath = beforeMetricsPath;
        this.afterMetricsPath = afterMetricsPath;
        this.outDir = outDir;
        this.formats = Collections.unmodifiableSet(EnumSet.copyOf(formats));
    }

    public Path getBeforeMetricsPath() {
        return beforeMetricsPath;
    }

    public Path getAfterMetricsPath() {
        return afterMetricsPath;
    }

    public Path getOutDir() {
        return outDir;
    }

    public Set<OutputFormat> getFormats() {
        return formats;
    }

    public boolean shouldGenerateHtml() {
        return formats.contains(OutputFormat.HTML);
    }
}
