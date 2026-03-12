package com.leralee.archanalyzer.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.leralee.archanalyzer.model.AnalysisResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Сохраняет результат анализа в JSON.
 */
public class JsonReportWriter {
    private final ObjectMapper objectMapper;

    public JsonReportWriter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void write(AnalysisResult result, Path outputFile) {
        try {
            Files.createDirectories(outputFile.getParent());
            objectMapper.writeValue(outputFile.toFile(), result);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать JSON-отчет: " + outputFile, e);
        }
    }
}
