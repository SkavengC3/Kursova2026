package ua.edu.fczi.ticketbooking.observer;

import java.util.EnumMap;
import java.util.Map;

import ua.edu.fczi.ticketbooking.event.DomainEvent;
import ua.edu.fczi.ticketbooking.event.EventKind;

/** Накопичує статистику: лічильники подій, кількість заброньованих і проданих місць. */
public final class StatisticsObserver implements EventObserver {
    private final Map<EventKind, Integer> counters = new EnumMap<>(EventKind.class);
    private int reservedSeats = 0;
    private int soldTickets = 0;

    @Override
    public void onEvent(DomainEvent event) {
        counters.merge(event.kind(), 1, Integer::sum);
        if (event.kind() == EventKind.BOOKING_CREATED) {
            Object count = event.attributes().get("seatCount");
            if (count instanceof Integer n) {
                reservedSeats += n;
            }
        }
        if (event.kind() == EventKind.BOOKING_PAID) {
            Object count = event.attributes().get("ticketCount");
            if (count instanceof Integer n) {
                soldTickets += n;
            }
        }
    }

    public int countOf(EventKind kind) {
        return counters.getOrDefault(kind, 0);
    }

    public int reservedSeats() {
        return reservedSeats;
    }

    public int soldTickets() {
        return soldTickets;
    }

    public String render() {
        StringBuilder sb = new StringBuilder("Статистика операцій:").append(System.lineSeparator());
        for (EventKind kind : EventKind.values()) {
            sb.append("  ").append(kind).append(": ").append(countOf(kind)).append(System.lineSeparator());
        }
        sb.append("  Заброньовано місць: ").append(reservedSeats).append(System.lineSeparator());
        sb.append("  Продано квитків: ").append(soldTickets).append(System.lineSeparator());
        return sb.toString();
    }
}
