package com.foreverbloom.service.impl;

import com.foreverbloom.dto.payment.PaymentResponse;
import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.Payment;
import com.foreverbloom.entity.enums.PaymentMethod;
import com.foreverbloom.entity.enums.PaymentStatus;
import com.foreverbloom.entity.enums.OrderStatus;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.OrderRepository;
import com.foreverbloom.repository.PaymentRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.PaymentService;
import com.foreverbloom.service.RazorpayService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final SecurityUtils securityUtils;
    private final RazorpayService razorpayService;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments() {
        return paymentRepository.findByUserId(securityUtils.getCurrentUserId()).stream()
                .map(dtoMapper::toPaymentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentForOrder(Long orderId) {
        Order order = getOwnedOrder(orderId);
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", orderId));
        return dtoMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse verifyRazorpayPayment(Long orderId, String razorpayPaymentId,
                                                 String razorpayOrderId, String signature) {
        Order order = getOwnedOrder(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot verify payment for a cancelled order");
        }
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", orderId));

        if (payment.getPaymentMethod() != PaymentMethod.RAZORPAY) {
            throw new BadRequestException("Only Razorpay payments can be verified through this endpoint");
        }
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return dtoMapper.toPaymentResponse(payment);
        }

        razorpayService.verifyPaymentSignature(razorpayPaymentId, razorpayOrderId, signature);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionId(razorpayPaymentId);
        return dtoMapper.toPaymentResponse(paymentRepository.save(payment));
    }

    private Order getOwnedOrder(Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }
}
