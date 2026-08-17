package ua.edu.fczi.ticketbooking.exception;

/** Заборонений перехід стану (наприклад, повторна оплата бронювання). */
public class InvalidOperationException extends BookingException {
    private static final long serialVersionUID = 1L;

    public InvalidOperationException(String message) {
        super(message);
    }
}
