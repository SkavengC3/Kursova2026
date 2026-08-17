package ua.edu.fczi.ticketbooking.observer;

import java.util.LinkedHashSet;
import java.util.Set;

import ua.edu.fczi.ticketbooking.event.DomainEvent;

/** Видавець подій: зберігає спостерігачів і послідовно сповіщає їх. */
public final class EventPublisher {
    private final Set<EventObserver> observers = new LinkedHashSet<>();

    public void subscribe(EventObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(EventObserver observer) {
        observers.remove(observer);
    }

    public void publish(DomainEvent event) {
        observers.forEach(observer -> observer.onEvent(event));
    }
}
