package devops.devoir01.model;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

public record ModelUpdate(
    @Size(min = 3, max = 50)
    @Pattern(regexp = "(?s).*\\S.*")
    String name,

    @Size(min = 6, max = 1000) String description,

    @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    String framework,

    @Pattern(regexp = "(?s).*\\S.*")
    String version,

    @URL @Size(min = 6, max = 200) String artifactUrl,
    @PositiveOrZero Long downloads,
    List<@NotNull String> tags
) {}
