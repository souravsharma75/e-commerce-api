package in.souravcom.service;

import in.souravcom.dto.OrderRequest;
import in.souravcom.dto.OrderResponse;
import in.souravcom.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderResponse getOrderById(Long id);
    PageResponse<OrderResponse> getOrders(Long userId, Pageable pageable);
    OrderResponse createOrder(OrderRequest orderRequest);
    OrderResponse cancelOrder(Long orderId);
}
