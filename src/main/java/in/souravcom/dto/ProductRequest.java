package in.souravcom.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 1000) String description,
        @NotNull @DecimalMin(value = "0.0",inclusive = false) @Digits(integer = 8, fraction = 2)
        BigDecimal unitPrice,
        @Size(max = 255) String imageUrl,
        @NotNull Boolean active,
        @NotNull @Min(0) int unitsInStock,
        @NotNull Long categoryId
) {}
