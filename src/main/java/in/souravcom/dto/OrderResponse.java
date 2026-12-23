package in.souravcom.dto;

import in.souravcom.entity.Order;
import in.souravcom.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdDate,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedDate(),
                order.getItems()
                        .stream()
                        .map(OrderItemResponse::from)
                        .toList()
        );
    }
}
