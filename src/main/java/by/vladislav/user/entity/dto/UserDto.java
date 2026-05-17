package by.vladislav.user.entity.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "User data transfer object")
public record UserDto(
    @Schema(description = "Unique identifier", example = "10", accessMode = Schema.AccessMode.READ_ONLY) 
    Long id,

    @NotBlank(message = "Name cannot be empty")
    @Size(min = 2, max = 30, message = "Name must be between 2 and 30 characters")
    @Schema(description = "User first name", example = "Vladislav") 
    String name,

    @NotBlank(message = "Surname cannot be empty")
    @Size(min = 2, max = 30, message = "Surname must be between 2 and 30 characters")
    @Schema(description = "User last name", example = "Syman") 
    String surname,

    @NotNull(message = "Birth date is mandatory") 
    @Past(message = "Birth date must be in the past")
    @Schema(description = "User's date of birth", example = "2006-08-22") 
    LocalDate birthDate,

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is mandatory")
    @Schema(description = "Email address", example = "vladislav@example.com") 
    String email,

    @Schema(description = "Account status", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    Boolean isActive,

    @Schema(description = "List of associated payment cards")
    Set<PaymentCardDto> cards,

    @Schema(description = "Registration timestamp", accessMode = Schema.AccessMode.READ_ONLY) 
    Instant createdAt,

    @Schema(description = "Profile last updated timestamp", accessMode = Schema.AccessMode.READ_ONLY) 
    Instant updatedAt
) {
  public UserDto { 
    if (cards == null) {
        cards = new HashSet<>();
    }  
  }
}
