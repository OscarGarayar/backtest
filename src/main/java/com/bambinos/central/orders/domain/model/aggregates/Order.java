package com.bambinos.central.orders.domain.model.aggregates;

import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.orders.domain.model.entities.OrderLine;
import com.bambinos.central.orders.domain.model.valueobjects.DiscountInfo;
import com.bambinos.central.shared.domain.model.valueobjects.Money;
import com.bambinos.central.orders.domain.model.valueobjects.OrderNumber;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
@Entity
@Table(name = "orders")
public class Order extends AuditableAbstractAggregateRoot<Order> {

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Embedded
    private OrderNumber orderNumber;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(name = "store_id")
    private Long storeId;

    @Column(name = "pickup_code", length = 6)
    private String pickupCode;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> orderLines = new ArrayList<>();

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "subtotal_amount"))
    })
    private Money subtotalAmount;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "couponCode", column = @Column(name = "coupon_code")),
        @AttributeOverride(name = "discountAmount", column = @Column(name = "discount_amount"))
    })
    private DiscountInfo discountInfo;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "total_amount"))
    })
    private Money totalAmount;

    protected Order() {}

    public Order(Long customerId, OrderNumber orderNumber, Long storeId){
        this.customerId = customerId;
        this.orderNumber = orderNumber;
        this.storeId = storeId;
        this.status = OrderStatus.CREATED;
        this.subtotalAmount = new Money(BigDecimal.ZERO);
        this.discountInfo = DiscountInfo.noDiscount();
        this.totalAmount = new Money(BigDecimal.ZERO);
    }

    public void addLine(Long variantId, String sku, Quantity quantity, Money unitPrice){
        OrderLine line = new OrderLine(this, variantId, sku, quantity, unitPrice);
        orderLines.add(line);
        recalculateAmounts();
    }

    public void applyCouponDiscount(String couponCode, BigDecimal discountAmount) {
        if (couponCode == null || couponCode.isBlank()) {
            throw new IllegalArgumentException("Coupon code cannot be null or empty");
        }
        if (discountAmount == null || discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative");
        }
        this.discountInfo = new DiscountInfo(couponCode, discountAmount);
        recalculateAmounts();
    }

    public void removeCouponDiscount() {
        this.discountInfo = DiscountInfo.noDiscount();
        recalculateAmounts();
    }

    private void recalculateAmounts() {
        BigDecimal subtotal = orderLines.stream()
                .map(line -> line.getUnitPrice().getAmount().multiply(BigDecimal.valueOf(line.getQuantity().getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.subtotalAmount = new Money(subtotal);

        BigDecimal discount = discountInfo.hasDiscount() ? discountInfo.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

        this.totalAmount = new Money(total);
    }

    public void confirm(){
        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel(){
        this.status = OrderStatus.CANCELLED;
    }

    public void markPaid(){
        if(this.status != OrderStatus.CONFIRMED){
            throw new IllegalStateException("Only CONFIRMED orders can be marked as PAID");
        }
        this.status = OrderStatus.PAID;
    }

    public void markReadyForPickup(){
        if(this.status != OrderStatus.PAID){
            throw new IllegalStateException("Only PAID orders can be marked as READY_FOR_PICKUP");
        }
        this.pickupCode = generatePickupCode();
        this.status = OrderStatus.READY_FOR_PICKUP;
    }

    public void markCompleted(String providedCode){
        if(this.status != OrderStatus.READY_FOR_PICKUP){
            throw new IllegalStateException("Only READY_FOR_PICKUP orders can be marked as COMPLETED");
        }
        if(this.pickupCode == null || !this.pickupCode.equals(providedCode)){
            throw new IllegalArgumentException("Invalid pickup code");
        }
        this.status = OrderStatus.COMPLETED;
    }

    private String generatePickupCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
