package ua.edu.fczi.ticketbooking.model;

import java.time.LocalDateTime;

public final class TheatreEvent extends TicketEvent {
    private static final long serialVersionUID = 1L;

    public TheatreEvent(String id, String title, LocalDateTime startsAt, Hall hall) {
        super(id, title, startsAt, hall);
    }

    @Override
    public EventType type() {
        return EventType.THEATRE;
    }
}
