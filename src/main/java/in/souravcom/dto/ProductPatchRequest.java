package in.souravcom.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductPatchRequest(
        @Size(min = 1, max = 255) String name,
        @Size(min = 1, max = 1000) String description,
        @DecimalMin(value = "0.0", inclusive = false) @Digits(integer = 8, fraction = 2)
        BigDecimal unitPrice,
        @Size(max = 255) String imageUrl,
        Boolean active,
        @Min(0) Integer unitsInStock,
        Long categoryId
) {

}
