package ua.edu.fczi.ticketbooking.exception;

/** Місце не існує в залі або вже заброньоване/продане. */
public class SeatUnavailableException extends BookingException {
    private static final long serialVersionUID = 1L;

    public SeatUnavailableException(String message) {
        super(message);
    }
}
