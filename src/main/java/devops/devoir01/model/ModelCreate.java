package devops.devoir01.model;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

public record ModelCreate(
    @NotBlank @Size(min = 3, max = 50) String name,
    @Size(min = 6, max = 1000) String description,
    @NotBlank @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other")
    String framework,
    @NotBlank String version,
    @URL @Size(min = 6, max = 200) String artifactUrl,
    @Min(0) @Max(0) Long downloads,
    List<@NotNull String> tags,
    @NotBlank String owner
) {}
