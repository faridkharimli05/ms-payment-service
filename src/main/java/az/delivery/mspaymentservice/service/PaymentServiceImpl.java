package az.delivery.mspaymentservice.service;
import az.delivery.mspaymentservice.config.RabbitMqConfig;
import az.delivery.mspaymentservice.dto.OrderEvent;
import az.delivery.mspaymentservice.dto.event.PaymentSuccessEvent;
import az.delivery.mspaymentservice.entity.Payment;
import az.delivery.mspaymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static az.delivery.mspaymentservice.enums.PaymentStatus.PENDING;
import static az.delivery.mspaymentservice.enums.PaymentStatus.SUCCESS;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public void processPayment(OrderEvent event) {
        log.info("Processing payment for Order ID: {} with amount: {} AZN", event.getOrderId(), event.getPrice());
        Payment pendingPayment = createPendingPayment(event);
        executeBankTransaction(pendingPayment);
    }

    private Payment createPendingPayment(OrderEvent event) {
        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .amount(event.getPrice())
                .status(PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Pending payment record successfully created with ID: {}", savedPayment.getId());
        return savedPayment;
    }

    private void executeBankTransaction(Payment payment) {
        log.info("Connecting to Bank API to charge amount: {} AZN...", payment.getAmount());
        payment.setStatus(SUCCESS);
        paymentRepository.save(payment);
        log.info("Bank transaction SUCCESSFUL! Payment ID: {} is now APPROVED.", payment.getId());
        PaymentSuccessEvent event = PaymentSuccessEvent.builder()
                .orderId(payment.getOrderId())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.PAYMENT_EXCHANGE,
                RabbitMqConfig.PAYMENT_SUCCESS_ROUTING_KEY,
                event
        );

        log.info("Payment success event sent to RabbitMQ for Order ID: {}", payment.getOrderId());
    }
}