package devops.devoir01.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;

public record UserUpdate(
        @Pattern(regexp = "mr|miss|dr|") String title,

        @Size(min = 2, max = 50)
        @Pattern(regexp = "(?s).*\\S.*")
        String firstName,

        @Size(min = 2, max = 50)
        @Pattern(regexp = "(?s).*\\S.*")
        String lastName,

        @Size(min = 2, max = 100) String organization,
        @PastOrPresent LocalDate dateOfBirth,
        String phone,
        @URL String picture,
        @Valid Location location
) {}