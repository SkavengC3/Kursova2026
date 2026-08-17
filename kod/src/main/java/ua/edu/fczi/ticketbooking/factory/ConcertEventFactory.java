package ua.edu.fczi.ticketbooking.factory;

import java.time.LocalDateTime;

import ua.edu.fczi.ticketbooking.model.ConcertEvent;
import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.TicketEvent;

public final class ConcertEventFactory implements EventFactory {
    @Override
    public TicketEvent create(String id, String title, LocalDateTime startsAt, Hall hall) {
        return new ConcertEvent(id, title, startsAt, hall);
    }
}
