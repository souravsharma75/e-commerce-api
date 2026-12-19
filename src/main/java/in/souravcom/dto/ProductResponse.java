package in.souravcom.dto;

import in.souravcom.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse (
        Long id,
        String name,
        String description,
        BigDecimal unitPrice,
        String imageUrl,
        boolean active,
        int unitsInStock,
        Long categoryId,
        String categoryName,
        LocalDateTime createdDate,
        LocalDateTime lastUpdatedDate
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getUnitPrice(),
                p.getImageUrl(),
                p.isActive(),
                p.getUnitsInStock(),
                p.getCategory().getId(),
                p.getCategory().getName(),
                p.getCreatedDate(),
                p.getLastUpdatedDate()
                );
    }
}
