package com.leralee.archanalyzer.model;

import java.nio.file.Path;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Параметры запуска анализа, полученные из CLI.
 */
public class AnalysisConfig {
    private final Path projectPath;
    private final AnalysisLevel level;
    private final Path outDir;
    private final Set<OutputFormat> formats;
    private final Pattern excludePattern;
    private final int maxDepth;
    private final boolean includeTests;
    private final Path asiConfigPath;

    public AnalysisConfig(
            Path projectPath,
            AnalysisLevel level,
            Path outDir,
            Set<OutputFormat> formats,
            Pattern excludePattern,
            int maxDepth,
            boolean includeTests,
            Path asiConfigPath
    ) {
        this.projectPath = projectPath;
        this.level = level;
        this.outDir = outDir;
        this.formats = Collections.unmodifiableSet(EnumSet.copyOf(formats));
        this.excludePattern = excludePattern;
        this.maxDepth = maxDepth;
        this.includeTests = includeTests;
        this.asiConfigPath = asiConfigPath;
    }

    public Path getProjectPath() {
        return projectPath;
    }

    public AnalysisLevel getLevel() {
        return level;
    }

    public Path getOutDir() {
        return outDir;
    }

    public Set<OutputFormat> getFormats() {
        return formats;
    }

    public Pattern getExcludePattern() {
        return excludePattern;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public boolean isIncludeTests() {
        return includeTests;
    }

    public Path getAsiConfigPath() {
        return asiConfigPath;
    }

    public boolean shouldGenerateHtml() {
        return formats.contains(OutputFormat.HTML);
    }

    public boolean isExcluded(String value) {
        return excludePattern != null && value != null && excludePattern.matcher(value).find();
    }

    public Map<String, Object> toRunParams() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("project", projectPath.toString());
        params.put("level", level.name().toLowerCase());
        params.put("out", outDir.toString());
        params.put("format", formats.stream().map(v -> v.name().toLowerCase()).toList());
        params.put("exclude", excludePattern == null ? "" : excludePattern.pattern());
        params.put("maxDepth", maxDepth);
        params.put("includeTests", includeTests);
        params.put("asiConfig", asiConfigPath == null ? "" : asiConfigPath.toString());
        return params;
    }
}
