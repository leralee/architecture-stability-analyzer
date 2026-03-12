package com.leralee.archanalyzer.parser;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Разрешает имя типа в fully-qualified имя внутреннего класса проекта.
 */
public class TypeNameResolver {

    public String resolve(
            String rawName,
            String currentPackage,
            Map<String, String> explicitImports,
            List<String> wildcardImports,
            Map<String, Set<String>> simpleNameIndex,
            Set<String> knownTypes
    ) {
        if (rawName == null || rawName.isBlank()) {
            return null;
        }

        String cleaned = rawName.trim();
        if (cleaned.contains(".")) {
            if (knownTypes.contains(cleaned)) {
                return cleaned;
            }

            String first = cleaned.substring(0, cleaned.indexOf('.'));
            String rest = cleaned.substring(cleaned.indexOf('.') + 1);
            String firstResolved = resolveSimple(first, currentPackage, explicitImports, wildcardImports, simpleNameIndex, knownTypes);
            if (firstResolved != null) {
                String nestedCandidate = firstResolved + "." + rest;
                if (knownTypes.contains(nestedCandidate)) {
                    return nestedCandidate;
                }
                if (knownTypes.contains(firstResolved)) {
                    return firstResolved;
                }
            }
            return knownTypes.contains(cleaned) ? cleaned : null;
        }

        return resolveSimple(cleaned, currentPackage, explicitImports, wildcardImports, simpleNameIndex, knownTypes);
    }

    private String resolveSimple(
            String simpleName,
            String currentPackage,
            Map<String, String> explicitImports,
            List<String> wildcardImports,
            Map<String, Set<String>> simpleNameIndex,
            Set<String> knownTypes
    ) {
        String importResolved = explicitImports.get(simpleName);
        if (importResolved != null && knownTypes.contains(importResolved)) {
            return importResolved;
        }

        String samePackageCandidate = currentPackage == null || currentPackage.isBlank()
                ? simpleName
                : currentPackage + "." + simpleName;
        if (knownTypes.contains(samePackageCandidate)) {
            return samePackageCandidate;
        }

        Set<String> indexed = simpleNameIndex.get(simpleName);
        if (indexed != null && indexed.size() == 1) {
            String only = indexed.iterator().next();
            if (knownTypes.contains(only)) {
                return only;
            }
        }

        for (String wildcardImport : wildcardImports) {
            String wildcardCandidate = wildcardImport + "." + simpleName;
            if (knownTypes.contains(wildcardCandidate)) {
                return wildcardCandidate;
            }
        }

        return null;
    }
}
