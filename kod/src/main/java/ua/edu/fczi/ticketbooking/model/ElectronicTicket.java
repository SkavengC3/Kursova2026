package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/** Електронний квиток на конкретне місце. */
public final class ElectronicTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String number;
    private final String eventId;
    private final String seatId;
    private final BigDecimal price;

    public ElectronicTicket(String number, String eventId, String seatId, BigDecimal price) {
        this.number = Objects.requireNonNull(number, "number");
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.seatId = Objects.requireNonNull(seatId, "seatId");
        this.price = Objects.requireNonNull(price, "price");
    }

    public String number() {
        return number;
    }

    public String eventId() {
        return eventId;
    }

    public String seatId() {
        return seatId;
    }

    public BigDecimal price() {
        return price;
    }

    @Override
    public String toString() {
        return number + " | подія " + eventId + " | місце " + seatId + " | " + price + " грн.";
    }
}
