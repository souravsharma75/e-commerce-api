package in.souravcom.service;

import in.souravcom.dto.OrderItemRequest;
import in.souravcom.dto.OrderRequest;
import in.souravcom.dto.OrderResponse;
import in.souravcom.dto.PageResponse;
import in.souravcom.entity.Order;
import in.souravcom.entity.OrderItem;
import in.souravcom.entity.Product;
import in.souravcom.entity.User;
import in.souravcom.enums.OrderStatus;
import in.souravcom.exception.*;
import in.souravcom.repository.OrderRepository;
import in.souravcom.repository.ProductRepository;
import in.souravcom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    @Override
    public OrderResponse getOrderById(Long id) {
        return OrderResponse.from(orderRepository.findById(id).orElseThrow(()->
                new OrderNotFoundException("Order not found with id: "+id)));
    }

    @Override
    public PageResponse<OrderResponse> getOrders(Long userId, Pageable pageable) {
        Page<Order> page = (userId == null)
                ? orderRepository.findAll(pageable)
                : orderRepository.findByUserId(userId, pageable);
        return PageResponse.from(page.map(OrderResponse::from));
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest orderRequest) {

        User user = userRepository.findById(orderRequest.userId()).orElseThrow(() ->
                new UserNotFoundException("User not found with id: "+orderRequest.userId()));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(BigDecimal.ZERO);

        Map<Long, Integer> productQuantities = new LinkedHashMap<>();
        for(OrderItemRequest itemRequest : orderRequest.items()) {
            productQuantities.merge(
                    itemRequest.productId(),
                    itemRequest.quantity(),
                    Integer::sum);
        }

        Map<Long, Product> products = productRepository.findAllByIdForUpdate(
                productQuantities.keySet())
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = products.get(entry.getKey());
            if (product == null) {
                throw  new ProductNotFoundException("Product not found with id: "+entry.getKey());
            }
            if (!product.isActive()) {
                throw new ProductNotAvailableException("Product is not available: "+product.getName());
            }
            if (product.getUnitsInStock() < entry.getValue()) {
                throw new InsufficientStockException("Insufficient stock for "+product.getName());
            }
            product.setUnitsInStock(product.getUnitsInStock() - entry.getValue());

            BigDecimal subTotal = product.getUnitPrice().multiply(BigDecimal.valueOf(entry.getValue()));

            order.setTotalAmount(order.getTotalAmount().add(subTotal));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(entry.getValue());
            orderItem.setUnitPrice(product.getUnitPrice());
            orderItem.setProduct(product);

            order.addItem(orderItem);
        }
        Order savedOrder = orderRepository.save(order);
        return OrderResponse.from(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() ->
                new OrderNotFoundException("Order not found with id: "+orderId));

        if(order.getStatus() != OrderStatus.CREATED) {
            throw new OrderCancellationException(
                    "Only orders in CREATED status can be cancelled (current: " +order.getStatus()+ ")");
        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setUnitsInStock(product.getUnitsInStock() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(order);
    }
}
