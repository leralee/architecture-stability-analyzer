package com.leralee.archanalyzer.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Результат парсинга: внутренние типы проекта и зависимости между ними.
 */
public class ProjectDependencyData {
    private final Set<String> classes;
    private final Map<String, String> classToPackage;
    private final Map<String, Set<String>> dependencies;

    public ProjectDependencyData(
            Set<String> classes,
            Map<String, String> classToPackage,
            Map<String, Set<String>> dependencies
    ) {
        this.classes = Collections.unmodifiableSet(new LinkedHashSet<>(classes));

        Map<String, String> packageCopy = new LinkedHashMap<>();
        classToPackage.forEach(packageCopy::put);
        this.classToPackage = Collections.unmodifiableMap(packageCopy);

        Map<String, Set<String>> depCopy = new LinkedHashMap<>();
        dependencies.forEach((k, v) -> depCopy.put(k, Collections.unmodifiableSet(new LinkedHashSet<>(v))));
        this.dependencies = Collections.unmodifiableMap(depCopy);
    }

    public Set<String> getClasses() {
        return classes;
    }

    public Map<String, String> getClassToPackage() {
        return classToPackage;
    }

    public Map<String, Set<String>> getDependencies() {
        return dependencies;
    }
}
