package ua.edu.fczi.ticketbooking.event;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Подія предметної області: час, тип, опис і довільні атрибути. */
public final class DomainEvent {
    private final Instant time;
    private final EventKind kind;
    private final String description;
    private final Map<String, Object> attributes;

    public DomainEvent(EventKind kind, String description, Map<String, Object> attributes) {
        this.time = Instant.now();
        this.kind = kind;
        this.description = description;
        this.attributes = Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
    }

    public Instant time() {
        return time;
    }

    public EventKind kind() {
        return kind;
    }

    public String description() {
        return description;
    }

    public Map<String, Object> attributes() {
        return attributes;
    }

    @Override
    public String toString() {
        return "[" + time + "] " + kind + " – " + description
                + (attributes.isEmpty() ? "" : " " + attributes);
    }
}
