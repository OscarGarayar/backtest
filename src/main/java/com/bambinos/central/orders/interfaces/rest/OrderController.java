package com.bambinos.central.orders.interfaces.rest;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import com.bambinos.central.orders.domain.services.OrderCommandService;
import com.bambinos.central.orders.domain.services.OrderQueryService;
import com.bambinos.central.orders.interfaces.rest.resources.request.AddOrderLineResource;
import com.bambinos.central.orders.interfaces.rest.resources.request.CancelOrderResource;
import com.bambinos.central.orders.interfaces.rest.resources.request.CompleteOrderResource;
import com.bambinos.central.orders.interfaces.rest.resources.request.CreateOrderResource;
import com.bambinos.central.orders.interfaces.rest.resources.response.OrderResource;
import com.bambinos.central.orders.interfaces.rest.transform.OrderResourceFromEntityAssembler;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderCommandService orderCommandService;
    private final OrderQueryService orderQueryService;

    public OrderController(OrderCommandService orderCommandService, OrderQueryService orderQueryService) {
        this.orderCommandService = orderCommandService;
        this.orderQueryService = orderQueryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<OrderResource> createOrder(
            @Valid @RequestBody CreateOrderResource resource) {
        Order order;
        if (resource.couponCode() != null && !resource.couponCode().isBlank()) {
            order = orderCommandService.createOrderWithCoupon(
                    resource.customerId(),
                    resource.storeId(),
                    resource.orderLines(),
                    resource.couponCode()
            );
        } else {
            order = orderCommandService.createOrder(
                    resource.customerId(),
                    resource.storeId(),
                    resource.orderLines()
            );
        }
        return ResponseEntity.ok(OrderResourceFromEntityAssembler.toResource(order));
    }

    @PostMapping("/{orderId}/lines")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<Void> addOrderLine(
            @PathVariable Long orderId,
            @Valid @RequestBody AddOrderLineResource resource) {
        orderCommandService.addOrderLine(orderId, resource);
        return ResponseEntity.noContent().build();
    }

//    @PostMapping("/{orderId}/confirm")
//    public ResponseEntity<OrderResource> confirmOrder(@PathVariable Long orderId){
//        orderCommandService.confirmOrder(orderId);
//        return orderQueryService.getById(orderId)
//                .map(OrderResourceFromEntityAssembler::toResource)
//                .map(ResponseEntity::ok)
//                .orElseGet(() -> ResponseEntity.notFound().build());
//    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId,
                                            @RequestBody(required = false) CancelOrderResource resource){
        orderCommandService.cancelOrder(orderId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/mark-paid")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<OrderResource> markOrderPaid(@PathVariable Long orderId){
        orderCommandService.markOrderPaid(orderId);
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{orderId}/mark-ready-pickup")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<OrderResource> markOrderReadyForPickup(@PathVariable Long orderId){
        orderCommandService.markOrderReadyForPickup(orderId);
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{orderId}/mark-completed")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<OrderResource> markOrderCompleted(
            @PathVariable Long orderId,
            @Valid @RequestBody CompleteOrderResource resource){
        orderCommandService.markOrderCompleted(orderId, resource.pickupCode());
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<OrderResource> getOrderById(@PathVariable Long orderId){
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-customer/{customerId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<Page<OrderResource>> getOrdersByCustomer(
            @PathVariable Long customerId, Pageable pageable){
        Page<OrderResource> page = orderQueryService.getByCustomerId(customerId, pageable)
                .map(OrderResourceFromEntityAssembler::toResource);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/by-status/{status}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<OrderResource>> getOrdersByStatus(
            @PathVariable String status, Pageable pageable){
        Page<OrderResource> page = orderQueryService.getByStatus(Enum.valueOf(OrderStatus.class, status.toUpperCase()), pageable)
                .map(OrderResourceFromEntityAssembler::toResource);
        return ResponseEntity.ok(page);
    }

    @PostMapping("/{orderId}/apply-coupon")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<OrderResource> applyCoupon(
            @PathVariable Long orderId,
            @RequestParam String couponCode) {
        orderCommandService.applyCoupon(orderId, couponCode);
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{orderId}/remove-coupon")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<OrderResource> removeCoupon(@PathVariable Long orderId) {
        orderCommandService.removeCoupon(orderId);
        return orderQueryService.getById(orderId)
                .map(OrderResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
