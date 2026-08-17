package ua.edu.fczi.ticketbooking.factory;

import java.time.LocalDateTime;

import ua.edu.fczi.ticketbooking.model.CinemaEvent;
import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.TicketEvent;

public final class CinemaEventFactory implements EventFactory {
    @Override
    public TicketEvent create(String id, String title, LocalDateTime startsAt, Hall hall) {
        return new CinemaEvent(id, title, startsAt, hall);
    }
}
