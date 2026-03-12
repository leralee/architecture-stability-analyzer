package com.leralee.archanalyzer.parser;

import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.ClassExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ArrayType;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.IntersectionType;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.ast.type.TypeParameter;
import com.github.javaparser.ast.type.UnionType;
import com.github.javaparser.ast.type.WildcardType;
import com.github.javaparser.ast.CompilationUnit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Извлекает структурные зависимости одного класса из AST.
 */
public class TypeDependencyExtractor {
    private final TypeNameResolver resolver = new TypeNameResolver();

    public Set<String> extractDependencies(
            CompilationUnit unit,
            TypeDeclaration<?> type,
            String currentPackage,
            Map<String, Set<String>> simpleNameIndex,
            Set<String> knownTypes
    ) {
        Set<String> rawCandidates = new LinkedHashSet<>();
        Map<String, String> explicitImports = new LinkedHashMap<>();
        List<String> wildcardImports = new ArrayList<>();

        for (ImportDeclaration importDeclaration : unit.getImports()) {
            if (importDeclaration.isAsterisk()) {
                wildcardImports.add(importDeclaration.getNameAsString());
                continue;
            }

            String importedName = importDeclaration.getNameAsString();
            if (importDeclaration.isStatic()) {
                int lastDot = importedName.lastIndexOf('.');
                if (lastDot > 0) {
                    importedName = importedName.substring(0, lastDot);
                }
            }

            rawCandidates.add(importedName);
            int shortNameDot = importedName.lastIndexOf('.');
            if (shortNameDot > 0 && shortNameDot < importedName.length() - 1) {
                explicitImports.put(importedName.substring(shortNameDot + 1), importedName);
            }
        }

        if (type instanceof ClassOrInterfaceDeclaration declaration) {
            declaration.getExtendedTypes().forEach(t -> collectTypeNames(t, rawCandidates));
            declaration.getImplementedTypes().forEach(t -> collectTypeNames(t, rawCandidates));
        }
        if (type instanceof EnumDeclaration declaration) {
            declaration.getImplementedTypes().forEach(t -> collectTypeNames(t, rawCandidates));
        }

        for (FieldDeclaration field : type.findAll(FieldDeclaration.class)) {
            collectTypeNames(field.getElementType(), rawCandidates);
        }

        for (MethodDeclaration method : type.findAll(MethodDeclaration.class)) {
            collectTypeNames(method.getType(), rawCandidates);
            method.getParameters().forEach(p -> collectTypeNames(p.getType(), rawCandidates));
            method.getThrownExceptions().forEach(t -> collectTypeNames(t, rawCandidates));
        }

        for (ConstructorDeclaration constructor : type.findAll(ConstructorDeclaration.class)) {
            constructor.getParameters().forEach(p -> collectTypeNames(p.getType(), rawCandidates));
            constructor.getThrownExceptions().forEach(t -> collectTypeNames(t, rawCandidates));
        }

        for (ObjectCreationExpr objectCreationExpr : type.findAll(ObjectCreationExpr.class)) {
            collectTypeNames(objectCreationExpr.getType(), rawCandidates);
        }

        for (ClassExpr classExpr : type.findAll(ClassExpr.class)) {
            collectTypeNames(classExpr.getType(), rawCandidates);
        }

        Set<String> resolvedDependencies = new LinkedHashSet<>();
        for (String rawCandidate : rawCandidates) {
            String resolved = resolver.resolve(
                    rawCandidate,
                    currentPackage,
                    explicitImports,
                    wildcardImports,
                    simpleNameIndex,
                    knownTypes
            );
            if (resolved != null) {
                resolvedDependencies.add(resolved);
            }
        }

        return resolvedDependencies;
    }

    private void collectTypeNames(Type type, Set<String> collector) {
        if (type == null) {
            return;
        }

        if (type.isPrimitiveType() || type.isVoidType() || type.isVarType() || type.isUnknownType()) {
            return;
        }

        if (type instanceof ClassOrInterfaceType classOrInterfaceType) {
            collector.add(classOrInterfaceType.getNameWithScope());
            classOrInterfaceType.getTypeArguments().ifPresent(typeArgs -> typeArgs.forEach(arg -> collectTypeNames(arg, collector)));
            return;
        }

        if (type instanceof ArrayType arrayType) {
            collectTypeNames(arrayType.getComponentType(), collector);
            return;
        }

        if (type instanceof WildcardType wildcardType) {
            wildcardType.getExtendedType().ifPresent(ext -> collectTypeNames(ext, collector));
            wildcardType.getSuperType().ifPresent(sup -> collectTypeNames(sup, collector));
            return;
        }

        if (type instanceof UnionType unionType) {
            unionType.getElements().forEach(t -> collectTypeNames(t, collector));
            return;
        }

        if (type instanceof IntersectionType intersectionType) {
            intersectionType.getElements().forEach(t -> collectTypeNames(t, collector));
            return;
        }

        if (type instanceof TypeParameter typeParameter) {
            typeParameter.getTypeBound().forEach(t -> collectTypeNames(t, collector));
        }
    }
}
