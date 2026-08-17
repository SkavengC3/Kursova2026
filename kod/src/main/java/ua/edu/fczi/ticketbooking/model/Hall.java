package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.Collection;

/** Зала зі схемою місць. */
public final class Hall implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final Map<String, Seat> seats = new LinkedHashMap<>();

    public Hall(String id, String name) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public void addSeat(Seat seat) {
        seats.put(seat.id(), seat);
    }

    public Seat seat(String seatId) {
        return seats.get(seatId);
    }

    public Collection<Seat> seats() {
        return seats.values();
    }

    /** Формує текстову схему зали, згруповану по рядах, з позначенням зайнятих місць. */
    public String renderScheme(java.util.Set<String> occupiedSeatIds) {
        Map<Integer, java.util.List<Seat>> byRow = new TreeMap<>();
        for (Seat seat : seats.values()) {
            byRow.computeIfAbsent(seat.rowNumber(), k -> new java.util.ArrayList<>()).add(seat);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Зала: ").append(name).append(System.lineSeparator());
        sb.append("[S] стандарт  [P] преміум  [V] VIP  [X] зайнято").append(System.lineSeparator());
        sb.append(System.lineSeparator());
        for (Map.Entry<Integer, java.util.List<Seat>> row : byRow.entrySet()) {
            row.getValue().sort((a, b) -> Integer.compare(a.numberInRow(), b.numberInRow()));
            StringBuilder line = new StringBuilder("Ряд " + row.getKey() + ": ");
            for (Seat seat : row.getValue()) {
                char mark = occupiedSeatIds.contains(seat.id()) ? 'X' : seat.shortLabel();
                line.append(seat.id()).append('[').append(mark).append("] ");
            }
            sb.append(line.toString().stripTrailing()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return name;
    }
}
