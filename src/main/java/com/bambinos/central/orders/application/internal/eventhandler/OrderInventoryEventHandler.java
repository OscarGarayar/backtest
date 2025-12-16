package com.bambinos.central.orders.application.internal.eventhandler;

import com.bambinos.central.orders.domain.services.OrderCommandService;
import com.bambinos.central.shared.domain.model.events.StockReservationFailedEvent;
import com.bambinos.central.shared.domain.model.events.StockReservedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OrderInventoryEventHandler {
    private final OrderCommandService orderCommandService;

    public OrderInventoryEventHandler(OrderCommandService orderCommandService) {
        this.orderCommandService = orderCommandService;
    }

    @EventListener
    public void handleStockReserved(StockReservedEvent event){
        orderCommandService.confirmOrder(event.orderId());
    }

    @EventListener
    public void handleStockReservationFailed(StockReservationFailedEvent event){
        orderCommandService.cancelOrder(event.orderId());
    }
}
