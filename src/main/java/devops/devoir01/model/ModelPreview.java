package devops.devoir01.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record ModelPreview(
    String id,
    String name,
    String description,
    String framework,
    String version,
    long downloads,
    List<String> tags,
    Instant publishDate,
    UserPreview owner
) {
    public static ModelPreview from(Model model) {
        String description = model.getDescription();

        if (description != null && description.length() > 50) {
            description = description.substring(0, 50);
        }

        return new ModelPreview(
            model.getId(), model.getName(), description,
            model.getFramework(), model.getVersion(), model.getDownloads(),
            new ArrayList<>(model.getTags()), model.getPublishDate(),
            UserPreview.from(model.getOwner())
        );
    }
}
