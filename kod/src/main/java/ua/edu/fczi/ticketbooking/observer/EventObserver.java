package ua.edu.fczi.ticketbooking.observer;

import ua.edu.fczi.ticketbooking.event.DomainEvent;

/** Одержувач подій предметної області (патерн Observer). */
public interface EventObserver {
    void onEvent(DomainEvent event);
}
