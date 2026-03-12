package com.leralee.archanalyzer.scoring;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Загружает веса ASI из JSON/YAML-конфига.
 */
public class AsiConfigLoader {

    public AsiWeights load(Path configPath) {
        if (configPath == null) {
            return new AsiWeights().normalized();
        }
        if (!Files.exists(configPath)) {
            throw new IllegalArgumentException("Файл ASI-конфига не найден: " + configPath);
        }

        String lower = configPath.toString().toLowerCase();
        ObjectMapper mapper = (lower.endsWith(".yaml") || lower.endsWith(".yml"))
                ? new ObjectMapper(new YAMLFactory())
                : new ObjectMapper();

        try {
            JsonNode root = mapper.readTree(configPath.toFile());
            JsonNode weightsNode = root.has("weights") ? root.get("weights") : root;

            AsiWeights weights = new AsiWeights();
            if (weightsNode.has("instability")) {
                weights.setInstability(weightsNode.get("instability").asDouble());
            }
            if (weightsNode.has("cycles")) {
                weights.setCycles(weightsNode.get("cycles").asDouble());
            }
            if (weightsNode.has("centrality")) {
                weights.setCentrality(weightsNode.get("centrality").asDouble());
            }
            if (weightsNode.has("coupling")) {
                weights.setCoupling(weightsNode.get("coupling").asDouble());
            }

            return weights.normalized();
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось прочитать ASI-конфиг: " + configPath, e);
        }
    }
}
