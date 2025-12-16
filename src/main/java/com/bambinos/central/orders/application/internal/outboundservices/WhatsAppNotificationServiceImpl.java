package com.bambinos.central.orders.application.internal.outboundservices;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.services.WhatsAppNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppNotificationServiceImpl implements WhatsAppNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsAppNotificationServiceImpl.class);

    @Override
    public void sendPaymentInstructions(Order order, String customerPhone) {
        // Simulación de envío de WhatsApp
        String message = buildPaymentInstructionsMessage(order);
        logger.info("📱 Enviando WhatsApp al número: {}", customerPhone);
        logger.info("📄 Mensaje:\n{}", message);

        // Aquí iría la integración real con API de WhatsApp Business
        // Por ejemplo: Twilio, WhatsApp Business API, etc.
    }

    @Override
    public void notifyOrderReady(Order order, String customerPhone) {
        String message = buildOrderReadyMessage(order);
        logger.info("📱 Enviando WhatsApp al número: {}", customerPhone);
        logger.info("📄 Mensaje:\n{}", message);
    }

    @Override
    public void notifyOrderReadyWithPickupCode(Order order, String customerPhone, String pickupCode) {
        String message = buildOrderReadyMessageWithCode(order, pickupCode);
        logger.info("📱 Enviando WhatsApp al número: {}", customerPhone);
        logger.info("📄 Mensaje:\n{}", message);
    }

    private String buildPaymentInstructionsMessage(Order order) {
        return String.format("""
            🎉 ¡Gracias por tu compra en Bambinos!
            
            📋 Orden: %s
            💰 Total a pagar: S/ %.2f
            
            Para completar tu pedido, realiza el pago a:
            
            💳 Cuentas bancarias:
            • BCP: 123-456789-0-12
            • Interbank: 987-654321-0-98
            
            📱 Yape/Plin:
            • 999-888-777
            
            ⚠️ IMPORTANTE:
            Por favor envía tu comprobante de pago respondiendo este mensaje.
            
            Una vez confirmado el pago, prepararemos tu pedido.
            """,
            order.getOrderNumber().getValue(),
            order.getTotalAmount().getAmount()
        );
    }

    private String buildOrderReadyMessage(Order order) {
        return String.format("""
            ✅ ¡Tu pedido está listo!
            
            📋 Orden: %s
            📍 Puedes recogerlo en nuestra tienda
            
            Horario de atención:
            Lunes a Viernes: 9am - 6pm
            Sábados: 10am - 2pm
            
            ¡Te esperamos! 🎈
            """,
            order.getOrderNumber().getValue()
        );
    }

    private String buildOrderReadyMessageWithCode(Order order, String pickupCode) {
        return String.format("""
            ✅ ¡Tu pedido está listo!
            
            📋 Orden: %s
            🔑 Código de recojo: %s
            
            📍 Puedes recogerlo en nuestra tienda
            
            ⚠️ IMPORTANTE:
            Deberás proporcionar este código al momento de recoger tu pedido.
            
            Horario de atención:
            Lunes a Viernes: 9am - 6pm
            Sábados: 10am - 2pm
            
            ¡Te esperamos! 🎈
            """,
            order.getOrderNumber().getValue(),
            pickupCode
        );
    }
}
