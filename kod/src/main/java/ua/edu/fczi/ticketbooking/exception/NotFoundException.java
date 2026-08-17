package ua.edu.fczi.ticketbooking.exception;

/** Сутність із заданим ідентифікатором відсутня у сховищі. */
public class NotFoundException extends BookingException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
