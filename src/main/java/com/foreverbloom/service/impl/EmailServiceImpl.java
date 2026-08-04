package com.foreverbloom.service.impl;

import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.OrderItem;
import com.foreverbloom.entity.User;
import com.foreverbloom.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private static final String BRAND = "ForeverBloom";

    private final ObjectProvider<JavaMailSender> javaMailSenderProvider;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.email.from:}")
    private String fromOverride;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    public EmailServiceImpl(ObjectProvider<JavaMailSender> javaMailSenderProvider) {
        this.javaMailSenderProvider = javaMailSenderProvider;
    }

    @Override
    public void sendRegistrationEmail(User user) {
        String subject = "Welcome to " + BRAND + "!";
        String body = """
                <html><body>
                <h2>Welcome to %s, %s!</h2>
                <p>Your account has been created successfully.</p>
                <p>Start exploring our hand-picked flower arrangements and enjoy same-day delivery.</p>
                <p><a href="%s">Browse the catalog</a></p>
                <p>Happy blooming,<br/>The %s Team</p>
                </body></html>
                """.formatted(BRAND, user.getFullName() != null ? user.getFullName() : user.getFirstName(),
                frontendBaseUrl, BRAND);
        send(user.getEmail(), subject, body);
    }

    @Override
    public void sendOrderConfirmationEmail(Order order) {
        String items = order.getItems() == null ? "" : order.getItems().stream()
                .map(item -> "<li>" + item.getProduct().getName() + " x " + item.getQuantity()
                        + " &mdash; " + item.getSubtotal() + "</li>")
                .reduce("", (a, b) -> a + b);
        String subject = "Order " + order.getOrderNumber() + " confirmed";
        String body = """
                <html><body>
                <h2>Thank you for your order, %s!</h2>
                <p>Your order <strong>%s</strong> has been placed successfully.</p>
                <ul>%s</ul>
                <p>Order total: <strong>%s</strong></p>
                <p>Estimated delivery: <strong>%s</strong></p>
                <p>We will notify you once your order is on the way.</p>
                <p>With love,<br/>The %s Team</p>
                </body></html>
                """.formatted(order.getUser().getFirstName(), order.getOrderNumber(), items,
                order.getTotalAmount(),
                order.getEstimatedDeliveryDate() != null ? order.getEstimatedDeliveryDate() : "5 business days",
                BRAND);
        send(order.getUser().getEmail(), subject, body);
    }

    @Override
    public void sendOrderDeliveredEmail(Order order) {
        String subject = "Your " + BRAND + " order has been delivered!";
        String body = """
                <html><body>
                <h2>Your order %s has been delivered!</h2>
                <p>We hope you love your flowers. If anything is not perfect, please reach out within 48 hours.</p>
                <p>Enjoy,<br/>The %s Team</p>
                </body></html>
                """.formatted(order.getOrderNumber(), BRAND);
        send(order.getUser().getEmail(), subject, body);
    }

    @Override
    public void sendPasswordResetEmail(User user, String resetLink) {
        String subject = "Reset your " + BRAND + " password";
        String body = """
                <html><body>
                <h2>Password reset request</h2>
                <p>Hi %s, we received a request to reset your password.</p>
                <p><a href="%s">Reset your password</a></p>
                <p>This link is valid for 30 minutes. If you did not request this, you can ignore this email.</p>
                <p>With love,<br/>The %s Team</p>
                </body></html>
                """.formatted(user.getFirstName(), resetLink, BRAND);
        send(user.getEmail(), subject, body);
    }

    private void send(String to, String subject, String htmlBody) {
        JavaMailSender sender = javaMailSenderProvider.getIfAvailable();
        if (sender == null) {
            log.warn("JavaMailSender is not configured; skipping email to {}", to);
            return;
        }
        if (!emailEnabled) {
            log.debug("Email sending is disabled (app.email.enabled=false); skipping email to {}", to);
            return;
        }
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(resolveFromAddress());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            sender.send(message);
            log.debug("Email sent to {}", to);
        } catch (MessagingException | MailException e) {
            log.warn("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private String resolveFromAddress() {
        if (StringUtils.hasText(fromOverride)) {
            return fromOverride;
        }
        if (StringUtils.hasText(mailUsername)) {
            return mailUsername;
        }
        return "no-reply@foreverbloom.com";
    }
}
