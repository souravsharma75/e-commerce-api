package in.souravcom.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotNull Long userId,
        @NotEmpty @Valid @Size(max = 50) List<OrderItemRequest> items
)
{}