package ua.edu.fczi.ticketbooking.model;

import java.time.LocalDateTime;

public final class ConcertEvent extends TicketEvent {
    private static final long serialVersionUID = 1L;

    public ConcertEvent(String id, String title, LocalDateTime startsAt, Hall hall) {
        super(id, title, startsAt, hall);
    }

    @Override
    public EventType type() {
        return EventType.CONCERT;
    }
}
