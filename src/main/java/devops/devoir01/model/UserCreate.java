package devops.devoir01.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;

public record UserCreate(
    @Pattern(regexp = "mr|miss|dr|") String title,
    @NotBlank @Size(min = 2, max = 50) String firstName,
    @NotBlank @Size(min = 2, max = 50) String lastName,
    @NotBlank @Email String email,
    @Size(min = 2, max = 100) String organization,
    @PastOrPresent LocalDate dateOfBirth,
    String phone,
    @URL String picture,
    @Valid Location location
) {}
