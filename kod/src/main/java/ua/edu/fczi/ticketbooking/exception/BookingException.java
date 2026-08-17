package ua.edu.fczi.ticketbooking.exception;

/** Базовий предметний виняток системи бронювання квитків. */
public class BookingException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}
