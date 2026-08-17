package ua.edu.fczi.ticketbooking.event;

/** Типи подій, які генерує система для спостерігачів. */
public enum EventKind {
    CUSTOMER_REGISTERED,
    EVENT_CREATED,
    BOOKING_CREATED,
    BOOKING_PAID,
    BOOKING_CANCELLED,
    BOOKING_EXPIRED,
    STATE_SAVED,
    STATE_LOADED
}
