package ua.edu.fczi.ticketbooking.memento;

import java.io.Serializable;
import java.util.List;
import ua.edu.fczi.ticketbooking.model.BookingStatus;
import ua.edu.fczi.ticketbooking.model.ElectronicTicket;

/**
 * Знімок стану {@code Booking}, який дозволяє відкотити бронювання до стану
 * перед невдалою оплатою (патерн Memento).
 */
public final class BookingMemento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final BookingStatus status;
    private final String paymentId;
    private final List<ElectronicTicket> tickets;

    public BookingMemento(BookingStatus status, String paymentId, List<ElectronicTicket> tickets) {
        this.status = status;
        this.paymentId = paymentId;
        this.tickets = tickets;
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
}
