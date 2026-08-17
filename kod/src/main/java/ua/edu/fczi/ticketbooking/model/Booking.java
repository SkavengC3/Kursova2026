package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import ua.edu.fczi.ticketbooking.exception.InvalidOperationException;
import ua.edu.fczi.ticketbooking.memento.BookingMemento;

/**
 * Бронювання квитків: пов'язує користувача, подію та множину місць,
 * інкапсулює життєвий цикл (RESERVED -&gt; PAID / CANCELLED / EXPIRED).
 */
public final class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String customerId;
    private final String eventId;
    private final Set<String> seatIds;
    private final BigDecimal total;
    private final Instant createdAt;
    private final Instant expiresAt;

    private BookingStatus status;
    private String paymentId;
    private List<ElectronicTicket> tickets = List.of();

    public Booking(String id, String customerId, String eventId, Set<String> seatIds,
                    BigDecimal total, Instant createdAt, Instant expiresAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.seatIds = new LinkedHashSet<>(seatIds);
        this.total = Objects.requireNonNull(total, "total");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
        this.status = BookingStatus.RESERVED;
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public String eventId() {
        return eventId;
    }

    public Set<String> seatIds() {
        return Set.copyOf(seatIds);
    }

    public BigDecimal total() {
        return total;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public BookingStatus status() {
        return status;
    }

    public String paymentId() {
        return paymentId;
    }

    public List<ElectronicTicket> tickets() {
        return tickets;
    }

    /** Переводить бронювання у стан PAID та прикріплює електронні квитки. */
    public void markPaid(String paymentId, List<ElectronicTicket> tickets) {
        if (status != BookingStatus.RESERVED) {
            throw new InvalidOperationException("Оплатити можна лише активне бронювання");
        }
        this.paymentId = paymentId;
        this.tickets = List.copyOf(tickets);
        this.status = BookingStatus.PAID;
    }

    /** Скасовує активне бронювання. */
    public void cancel() {
        if (status != BookingStatus.RESERVED) {
            throw new InvalidOperationException("Скасувати можна лише активне бронювання");
        }
        this.status = BookingStatus.CANCELLED;
    }

    /** Якщо строк неоплаченого бронювання минув, переводить його у стан EXPIRED. */
    public boolean expireAt(Instant now) {
        if (status == BookingStatus.RESERVED && !now.isBefore(expiresAt)) {
            status = BookingStatus.EXPIRED;
            return true;
        }
        return false;
    }

    /** Чи блокує це бронювання місце (лише активні стани). */
    public boolean blocksSeat() {
        return status == BookingStatus.RESERVED || status == BookingStatus.PAID;
    }

    public BookingMemento createMemento() {
        return new BookingMemento(status, paymentId, tickets);
    }

    public void restore(BookingMemento memento) {
        this.status = memento.status();
        this.paymentId = memento.paymentId();
        this.tickets = memento.tickets();
    }

    @Override
    public String toString() {
        return id + " [" + status + "] " + seatIds + " = " + total + " грн.";
    }
}
