package by.vladislav.user.entity.dto;

import java.time.Instant;
import java.time.YearMonth;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Payment card data transfer object")
public record PaymentCardDto(
    @Schema(description = "Unique identifier", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    Long id,

    @Schema(description = "Owner id", accessMode = Schema.AccessMode.READ_ONLY)
    Long userId,

    @NotNull(message = "Card number is mandatory")
    @Min(value = 1000000000000000L, message = "Card number must be 16 digits")
    @Max(value = 9999999999999999L, message = "Card number must be 16 digits")
    @Schema(description = "16-digit card number", example = "4444555566667777")
    Long number,

    @NotBlank(message = "Cardholder name cannot be empty")
    @Size(min = 2, max = 50, message = "Holder name must be between 2 and 50 characters")
    @Schema(description = "Name as it appears on the card", example = "VLADISLAV SYMAN")
    String holder,

    @NotNull(message = "Expiration date is mandatory")
    @Schema(description = "Expiration date (YYYY-MM)", example = "2028-12")
    YearMonth expirationDate,

    @Schema(description = "Card activity status", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    Boolean isActive,

    @Schema(description = "Creation timestamp", accessMode = Schema.AccessMode.READ_ONLY)
    Instant createdAt,

    @Schema(description = "Last update timestamp", accessMode = Schema.AccessMode.READ_ONLY)
    Instant updatedAt
) {}
