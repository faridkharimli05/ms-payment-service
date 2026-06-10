package az.delivery.mspaymentservice.consumer;



import az.delivery.mspaymentservice.config.RabbitMqConfig;
import az.delivery.mspaymentservice.dto.OrderEvent;
import az.delivery.mspaymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedConsumer {

    private final PaymentService paymentService;

    @RabbitListener(queues = RabbitMqConfig.PAYMENT_QUEUE)
    public void consumeOrderCreatedEvent(OrderEvent event) {
        log.info("RabbitMQ: New ORDER_CREATED event captured from exchange -> {}", event);
        paymentService.processPayment(event);
    }
}

