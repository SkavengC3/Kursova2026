package ua.edu.fczi.ticketbooking.factory;

import java.time.LocalDateTime;

import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.TicketEvent;

/** Фабричний метод створення конкретної події (патерн Factory Method). */
public interface EventFactory {
    TicketEvent create(String id, String title, LocalDateTime startsAt, Hall hall);
}
