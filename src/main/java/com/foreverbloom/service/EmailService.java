package com.foreverbloom.service;

import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.User;

public interface EmailService {

    void sendRegistrationEmail(User user);

    void sendOrderConfirmationEmail(Order order);

    void sendOrderDeliveredEmail(Order order);

    void sendPasswordResetEmail(User user, String resetLink);
}
