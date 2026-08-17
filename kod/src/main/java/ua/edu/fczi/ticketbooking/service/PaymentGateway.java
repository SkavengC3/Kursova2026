package ua.edu.fczi.ticketbooking.service;

import java.math.BigDecimal;

/** Абстракція платіжного шлюзу — дозволяє підключити реальний сервіс оплати. */
public interface PaymentGateway {
    PaymentReceipt pay(String bookingId, BigDecimal amount);
}
