package az.delivery.mspaymentservice.service;
import az.delivery.mspaymentservice.dto.OrderEvent;

public interface PaymentService {
    void processPayment(OrderEvent event);
}
