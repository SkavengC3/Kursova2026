package ua.edu.fczi.ticketbooking.service;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Демонстраційна (імітована) реалізація платіжного шлюзу. Не звертається до
 * зовнішньої мережі, але перевіряє суму й генерує унікальний номер транзакції.
 */
public final class DemoPaymentGateway implements PaymentGateway {
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public PaymentReceipt pay(String bookingId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сума оплати має бути додатною");
        }
        String transactionId = "P-" + String.format("%09d", counter.getAndIncrement());
        return new PaymentReceipt(transactionId, amount);
    }
}
