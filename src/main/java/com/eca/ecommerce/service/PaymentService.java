package com.eca.ecommerce.service;

import com.eca.ecommerce.dto.PaymentRequest;
import com.eca.ecommerce.dto.PaymentResponse;
import com.eca.ecommerce.model.Cart;
import com.eca.ecommerce.model.OrderRecord;
import com.eca.ecommerce.model.PaymentStatus;
import com.eca.ecommerce.repository.OrderRecordRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final CartService cartService;
    private final OrderRecordRepository orderRecordRepository;

    public PaymentService(CartService cartService, OrderRecordRepository orderRecordRepository) {
        this.cartService = cartService;
        this.orderRecordRepository = orderRecordRepository;
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        Cart checkedOutCart = cartService.checkoutCart(request.getCartId());

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setCartId(checkedOutCart.getId());
        orderRecord.setAmount(checkedOutCart.getTotalAmount());
        orderRecord.setPaymentStatus(PaymentStatus.SUCCESS);
        orderRecord.setPaymentReference(transactionId + "-" + request.getPaymentMethod().toUpperCase());
        orderRecord = orderRecordRepository.save(orderRecord);

        PaymentResponse response = new PaymentResponse();
        response.setSuccess(true);
        response.setMessage("Payment simulated successfully");
        response.setOrderId(orderRecord.getId());
        response.setTransactionId(transactionId);
        return response;
    }
}
