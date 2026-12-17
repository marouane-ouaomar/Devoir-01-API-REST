package devops.devoir01.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record ModelResponse(
    String id,
    String name,
    String description,
    String framework,
    String version,
    String artifactUrl,
    long downloads,
    List<String> tags,
    Instant publishDate,
    UserPreview owner
) {
    public static ModelResponse from(Model model) {
        return new ModelResponse(
            model.getId(), model.getName(), model.getDescription(),
            model.getFramework(), model.getVersion(), model.getArtifactUrl(),
            model.getDownloads(), new ArrayList<>(model.getTags()),
            model.getPublishDate(), UserPreview.from(model.getOwner())
        );
    }
}
