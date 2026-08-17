package ua.edu.fczi.ticketbooking.factory;

import ua.edu.fczi.ticketbooking.model.EventType;

/** Централізований вибір конкретної фабрики за типом заходу. */
public final class EventFactoryProvider {
    private EventFactoryProvider() {
    }

    public static EventFactory forType(EventType type) {
        return switch (type) {
            case CINEMA -> new CinemaEventFactory();
            case THEATRE -> new TheatreEventFactory();
            case CONCERT -> new ConcertEventFactory();
        };
    }
}
