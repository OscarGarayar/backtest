package com.bambinos.central.Inventory.application.internal.eventhandler;

import com.bambinos.central.Inventory.domain.service.InventoryCommandService;
import com.bambinos.central.orders.domain.model.events.OrderCancelledEvent;
import com.bambinos.central.orders.domain.model.events.OrderCreatedEvent;
import com.bambinos.central.orders.domain.model.events.OrderLineCreated;
import com.bambinos.central.orders.domain.model.events.OrderPaidEvent;
import com.bambinos.central.shared.domain.model.events.StockReservationFailedEvent;
import com.bambinos.central.shared.domain.model.events.StockReservedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryOrderEventHandler {
    private final InventoryCommandService inventoryCommandService;
    private final ApplicationEventPublisher eventPublisher;

    public InventoryOrderEventHandler(InventoryCommandService inventoryCommandService, ApplicationEventPublisher eventPublisher) {
        this.inventoryCommandService = inventoryCommandService;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        try {
            for (OrderLineCreated line : event.orderLines()) {
                inventoryCommandService.reserveStock(line.variantId(), line.quantity());
            }
            eventPublisher.publishEvent(new StockReservedEvent(event.orderId()));
        } catch (Exception ex) {
            eventPublisher.publishEvent(new StockReservationFailedEvent(event.orderId(), ex.getMessage()));
        }
    }


    @EventListener
    public void handleOrderCancelled(OrderCancelledEvent event){
        for(OrderLineCreated line : event.orderLines()){
            inventoryCommandService.releaseStock(line.variantId(), line.quantity());
        }
        eventPublisher.publishEvent(new StockReservedEvent(event.orderId()));
    }

    @EventListener
    public void handleOrderPaid(OrderPaidEvent event){
        // Cuando la orden se marca como pagada, confirmamos las reservas
        // Esto reduce el reserved_quantity y el quantity_onhand
        try {
            for (OrderLineCreated line : event.orderLines()) {
                inventoryCommandService.commitReservation(line.variantId(), line.quantity());
            }
        } catch (Exception ex) {
            // Log del error pero no revertimos el pago
            System.err.println("Error committing inventory for paid order: " + ex.getMessage());
        }
    }
}
