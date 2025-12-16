package com.bambinos.central.orders.application.internal.commandservice;

import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.model.events.*;
import com.bambinos.central.orders.application.internal.outboundservices.acl.ExternalStoreService;
import com.bambinos.central.orders.domain.services.WhatsAppNotificationService;
import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.model.commands.ApplyCouponCommand;
import com.bambinos.central.pricing.domain.model.valueobjects.CouponApplicationResult;
import com.bambinos.central.pricing.domain.services.CouponCommandService;
import com.bambinos.central.pricing.domain.services.PricingQueryService;
import com.bambinos.central.shared.domain.model.valueobjects.Money;
import com.bambinos.central.orders.domain.model.valueobjects.OrderNumber;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import com.bambinos.central.orders.domain.services.OrderCommandService;
import com.bambinos.central.orders.infrastructure.persistence.jpa.OrderRepository;
import com.bambinos.central.orders.interfaces.rest.resources.request.AddOrderLineResource;
import com.bambinos.central.customer.infrastructure.persistence.jpa.CustomerRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderCommandServiceImpl implements OrderCommandService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final CouponCommandService couponCommandService;
    private final PricingQueryService pricingQueryService;
    private final ExternalStoreService externalStoreService;
    private final WhatsAppNotificationService whatsAppService;
    private final CustomerRepository customerRepository;

    public OrderCommandServiceImpl(OrderRepository orderRepository,
                                   ApplicationEventPublisher eventPublisher,
                                   CouponCommandService couponCommandService,
                                   PricingQueryService pricingQueryService,
                                   ExternalStoreService externalStoreService,
                                   WhatsAppNotificationService whatsAppService,
                                   CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.couponCommandService = couponCommandService;
        this.pricingQueryService = pricingQueryService;
        this.externalStoreService = externalStoreService;
        this.whatsAppService = whatsAppService;
        this.customerRepository = customerRepository;
    }

    @Override
    public Order createOrder(Long customerId, Long storeId, List<AddOrderLineResource> initialLines) {
        validateStore(storeId);

        Order order = new Order(customerId, new OrderNumber("ORD-" + System.currentTimeMillis()), storeId);

        if (initialLines != null) {
            for (AddOrderLineResource line : initialLines) {
                Money unitPrice = getPriceForVariant(line.variantId());
                order.addLine(
                        line.variantId(),
                        line.sku(),
                        new Quantity(line.quantity()),
                        unitPrice
                );
            }
        }

        Order saved = orderRepository.save(order);

        List<OrderLineCreated> lines = saved.getOrderLines()
                .stream()
                .map(l -> new OrderLineCreated(l.getVariantId(), l.getQuantity().getValue()))
                .toList();

        eventPublisher.publishEvent(new OrderCreatedEvent(saved.getId(), customerId, lines));
        return saved;
    }

    @Override
    public Order createOrderWithCoupon(Long customerId, Long storeId, List<AddOrderLineResource> initialLines, String couponCode) {
        validateStore(storeId);

        Order order = new Order(customerId, new OrderNumber("ORD-" + System.currentTimeMillis()), storeId);

        if (initialLines != null) {
            for (AddOrderLineResource line : initialLines) {
                Money unitPrice = getPriceForVariant(line.variantId());
                order.addLine(
                        line.variantId(),
                        line.sku(),
                        new Quantity(line.quantity()),
                        unitPrice
                );
            }
        }

        if (couponCode != null && !couponCode.isBlank()) {
            ApplyCouponCommand command = new ApplyCouponCommand(
                    couponCode,
                    order.getSubtotalAmount().getAmount(),
                    customerId
            );

            CouponApplicationResult result = couponCommandService.handle(command);

            if (result.applied()) {
                order.applyCouponDiscount(result.couponCode(), result.discountAmount());
            } else {
                throw new IllegalStateException("Coupon could not be applied: " + result.message());
            }
        }

        Order saved = orderRepository.save(order);

        List<OrderLineCreated> lines = saved.getOrderLines()
                .stream()
                .map(l -> new OrderLineCreated(l.getVariantId(), l.getQuantity().getValue()))
                .toList();

        eventPublisher.publishEvent(new OrderCreatedEvent(saved.getId(), customerId, lines));
        return saved;
    }

    @Override
    public void addOrderLine(Long orderId, AddOrderLineResource resource) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot add lines to an order that is not in CREATED status");
        }

        Money unitPrice = getPriceForVariant(resource.variantId());
        order.addLine(resource.variantId(), resource.sku(), new Quantity(resource.quantity()), unitPrice);
        orderRepository.save(order);
    }

    @Override
    public void applyCoupon(Long orderId, String couponCode) {
        Order order = getOrderOrThrow(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot apply coupon to an order that is not in CREATED status");
        }

        ApplyCouponCommand command = new ApplyCouponCommand(
                couponCode,
                order.getSubtotalAmount().getAmount(),
                order.getCustomerId()
        );

        CouponApplicationResult result = couponCommandService.handle(command);

        if (result.applied()) {
            order.applyCouponDiscount(result.couponCode(), result.discountAmount());
            orderRepository.save(order);
        } else {
            throw new IllegalStateException("Coupon could not be applied: " + result.message());
        }
    }

    @Override
    public void removeCoupon(Long orderId) {
        Order order = getOrderOrThrow(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot remove coupon from an order that is not in CREATED status");
        }

        order.removeCouponDiscount();
        orderRepository.save(order);
    }

    @Override
    public void confirmOrder(Long orderId) {
        Order order = getOrderOrThrow(orderId);
        order.confirm();
        Order saved = orderRepository.save(order);

        // Publicar evento de reserva de inventario
        List<OrderLineCreated> orderLines = order.getOrderLines()
                .stream()
                .map(line -> new OrderLineCreated(line.getVariantId(), line.getQuantity().getValue()))
                .toList();
        eventPublisher.publishEvent(new OrderConfirmedEvent(orderId));

        // Enviar WhatsApp con instrucciones de pago
        String customerPhone = getCustomerPhone(order.getCustomerId());
        if (customerPhone != null) {
            whatsAppService.sendPaymentInstructions(saved, customerPhone);
        }
    }

    @Override
    public void cancelOrder(Long orderId) {
        Order order = getOrderOrThrow(orderId);
        order.cancel();
        orderRepository.save(order);

        List<OrderLineCreated> orderLines = order.getOrderLines()
                .stream()
                .map(line -> new OrderLineCreated(line.getVariantId(), line.getQuantity().getValue()))
                .toList();
        eventPublisher.publishEvent(
                new OrderCancelledEvent(orderId, "Cancelled by user or system", orderLines)
        );
    }

    @Override
    public void markOrderPaid(Long orderId) {
        Order order = getOrderOrThrow(orderId);
        order.markPaid();
        Order saved = orderRepository.save(order);

        // Publicar evento para confirmar inventario (commit)
        List<OrderLineCreated> orderLines = order.getOrderLines()
                .stream()
                .map(line -> new OrderLineCreated(line.getVariantId(), line.getQuantity().getValue()))
                .toList();
        eventPublisher.publishEvent(new OrderPaidEvent(orderId, orderLines, order.getCustomerId()));
    }

    @Override
    public void markOrderReadyForPickup(Long orderId) {
        Order order = getOrderOrThrow(orderId);
        order.markReadyForPickup();
        Order saved = orderRepository.save(order);

        // Notificar al cliente que puede recoger con el código
        String customerPhone = getCustomerPhone(order.getCustomerId());
        if (customerPhone != null) {
            whatsAppService.notifyOrderReadyWithPickupCode(saved, customerPhone, saved.getPickupCode());
        }
    }

    @Override
    public void markOrderCompleted(Long orderId, String pickupCode) {
        Order order = getOrderOrThrow(orderId);
        order.markCompleted(pickupCode);
        orderRepository.save(order);
    }

    private void validateStore(Long storeId) {
        if (storeId == null) {
            throw new IllegalArgumentException("Store ID is required");
        }
        if (!externalStoreService.isStoreActiveAndAvailable(storeId)) {
            String storeName = externalStoreService.getStoreName(storeId);
            if (storeName == null) {
                throw new IllegalArgumentException("Store with ID " + storeId + " does not exist");
            } else {
                throw new IllegalArgumentException("Store '" + storeName + "' is not available for pickup");
            }
        }
    }

    private Money getPriceForVariant(Long variantId) {
        return pricingQueryService.getPriceByVariant(variantId)
                .map(Price::getBasePrice)
                .orElseThrow(() -> new IllegalArgumentException("Price not found for variant: " + variantId));
    }

    private Order getOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
    }

    private String getCustomerPhone(Long customerId) {
        return customerRepository.findById(customerId)
                .map(customer -> customer.getContactInfo().getPhone())
                .orElse(null);
    }
}
