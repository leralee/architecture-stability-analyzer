package com.leralee.archanalyzer.parser;

import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.leralee.archanalyzer.model.AnalysisConfig;
import com.leralee.archanalyzer.model.ProjectDependencyData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Парсит Java-исходники и строит набор структурных зависимостей между внутренними типами проекта.
 */
public class JavaSourceParser {
    private static final String MAIN_JAVA = "src/main/java";
    private static final String TEST_JAVA = "src/test/java";

    private final TypeDependencyExtractor extractor = new TypeDependencyExtractor();

    public JavaSourceParser() {
        ParserConfiguration parserConfiguration = new ParserConfiguration();
        parserConfiguration.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        StaticJavaParser.setConfiguration(parserConfiguration);
    }

    public ProjectDependencyData parseProject(AnalysisConfig config) {
        List<Path> sourceRoots = new ArrayList<>();
        Path mainRoot = config.getProjectPath().resolve(MAIN_JAVA);
        if (Files.exists(mainRoot)) {
            sourceRoots.add(mainRoot);
        }
        if (config.isIncludeTests()) {
            Path testRoot = config.getProjectPath().resolve(TEST_JAVA);
            if (Files.exists(testRoot)) {
                sourceRoots.add(testRoot);
            }
        }

        if (sourceRoots.isEmpty()) {
            throw new IllegalArgumentException("В проекте не найдены папки src/main/java или src/test/java");
        }

        List<Path> javaFiles = collectJavaFiles(sourceRoots, config.getMaxDepth(), config);
        ParsedIndex index = buildIndex(javaFiles, config);
        Map<String, Set<String>> dependencies = buildDependencies(index, config);

        return new ProjectDependencyData(index.types, index.classToPackage, dependencies);
    }

    private List<Path> collectJavaFiles(List<Path> sourceRoots, int maxDepth, AnalysisConfig config) {
        List<Path> files = new ArrayList<>();
        for (Path sourceRoot : sourceRoots) {
            try (var stream = Files.walk(sourceRoot, maxDepth)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".java"))
                        .filter(path -> !config.isExcluded(path.toString()))
                        .forEach(files::add);
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось обойти директорию: " + sourceRoot, e);
            }
        }
        return files;
    }

    private ParsedIndex buildIndex(List<Path> javaFiles, AnalysisConfig config) {
        Set<String> types = new LinkedHashSet<>();
        Map<String, String> classToPackage = new LinkedHashMap<>();
        Map<Path, CompilationUnit> units = new LinkedHashMap<>();

        for (Path javaFile : javaFiles) {
            try {
                CompilationUnit unit = StaticJavaParser.parse(javaFile);
                units.put(javaFile, unit);

                String packageName = unit.getPackageDeclaration().map(pd -> pd.getNameAsString()).orElse("");
                for (TypeDeclaration<?> type : unit.getTypes()) {
                    String fqn = packageName.isBlank() ? type.getNameAsString() : packageName + "." + type.getNameAsString();
                    if (config.isExcluded(fqn)) {
                        continue;
                    }
                    types.add(fqn);
                    classToPackage.put(fqn, packageName.isBlank() ? "<default>" : packageName);
                }
            } catch (ParseProblemException | IOException ex) {
                System.err.printf("[WARN] Пропуск файла %s: %s%n", javaFile, ex.getMessage());
            }
        }

        Map<String, Set<String>> simpleNameIndex = new LinkedHashMap<>();
        for (String type : types) {
            String simple = type.contains(".") ? type.substring(type.lastIndexOf('.') + 1) : type;
            simpleNameIndex.computeIfAbsent(simple, ignored -> new LinkedHashSet<>()).add(type);
        }

        return new ParsedIndex(types, classToPackage, units, simpleNameIndex);
    }

    private Map<String, Set<String>> buildDependencies(ParsedIndex index, AnalysisConfig config) {
        Map<String, Set<String>> dependencies = new LinkedHashMap<>();
        index.types.forEach(type -> dependencies.put(type, new LinkedHashSet<>()));

        for (CompilationUnit unit : index.units.values()) {
            String packageName = unit.getPackageDeclaration().map(pd -> pd.getNameAsString()).orElse("");
            for (TypeDeclaration<?> typeDeclaration : unit.getTypes()) {
                String sourceFqn = packageName.isBlank()
                        ? typeDeclaration.getNameAsString()
                        : packageName + "." + typeDeclaration.getNameAsString();

                if (!index.types.contains(sourceFqn)) {
                    continue;
                }

                Set<String> extracted = extractor.extractDependencies(
                        unit,
                        typeDeclaration,
                        packageName,
                        index.simpleNameIndex,
                        index.types
                );

                for (String target : extracted) {
                    if (!Objects.equals(sourceFqn, target) && index.types.contains(target)) {
                        dependencies.get(sourceFqn).add(target);
                    }
                }
            }
        }

        return dependencies;
    }

    private record ParsedIndex(
            Set<String> types,
            Map<String, String> classToPackage,
            Map<Path, CompilationUnit> units,
            Map<String, Set<String>> simpleNameIndex
    ) {
    }
}
