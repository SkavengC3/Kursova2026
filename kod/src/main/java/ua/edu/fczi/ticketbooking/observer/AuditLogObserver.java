package ua.edu.fczi.ticketbooking.observer;

import java.util.ArrayList;
import java.util.List;

import ua.edu.fczi.ticketbooking.event.DomainEvent;

/** Веде журнал усіх подій системи у порядку виникнення. */
public final class AuditLogObserver implements EventObserver {
    private final List<DomainEvent> log = new ArrayList<>();

    @Override
    public void onEvent(DomainEvent event) {
        log.add(event);
    }

    public List<DomainEvent> events() {
        return List.copyOf(log);
    }

    public List<DomainEvent> lastEvents(int n) {
        int from = Math.max(0, log.size() - n);
        return List.copyOf(log.subList(from, log.size()));
    }
}
