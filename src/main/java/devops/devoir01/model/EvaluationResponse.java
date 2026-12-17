package devops.devoir01.model;

import java.time.Instant;

public record EvaluationResponse(
    String id,
    String metric,
    double value,
    String datasetName,
    String comment,
    UserPreview author,
    String model,
    Instant publishDate
) {
    public static EvaluationResponse from(Evaluation evaluation) {
        return new EvaluationResponse(
            evaluation.getId(), evaluation.getMetric(), evaluation.getValue(),
            evaluation.getDatasetName(), evaluation.getComment(),
            UserPreview.from(evaluation.getAuthor()),
            evaluation.getModel().getId(), evaluation.getPublishDate()
        );
    }
}
