package com.devops.tp1.dto;

/** Complete evaluation representation. */
public record EvaluationDTO(
        String id,
        String metric,
        double value,
        String datasetName,
        String comment,
        UserPreviewDTO author,
        String model,
        String publishDate
) {
}
