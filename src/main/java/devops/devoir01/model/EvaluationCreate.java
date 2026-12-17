package devops.devoir01.model;

import jakarta.validation.constraints.*;

public record EvaluationCreate(
    @NotBlank @Pattern(regexp = "accuracy|f1|auc|rmse|mae") String metric,
    @NotNull @PositiveOrZero Double value,
    @Size(min = 2, max = 100) String datasetName,
    @Size(min = 2, max = 500) String comment,
    @NotBlank String author,
    @NotBlank String model
) {}
