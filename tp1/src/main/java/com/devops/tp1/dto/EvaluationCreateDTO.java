package com.devops.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of POST /api/evaluations. */
public record EvaluationCreateDTO(

        @NotBlank
        @Pattern(regexp = "^(accuracy|f1|auc|rmse|mae)$",
                message = "metric must be one of accuracy, f1, auc, rmse, mae")
        String metric,

        @NotNull
        Double value,

        @NotBlank
        @Size(min = 2, max = 100)
        String datasetName,

        @Size(min = 2, max = 500)
        String comment,

        @NotBlank
        @Pattern(regexp = "^\\d+$", message = "author must be a numeric user id")
        String author,

        @NotBlank
        @Pattern(regexp = "^\\d+$", message = "model must be a numeric model id")
        String model
) {
}
