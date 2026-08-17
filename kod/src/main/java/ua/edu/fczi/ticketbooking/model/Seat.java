package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.util.Objects;

/** Одне місце в залі: номер ряду, номер у ряду та цінова категорія. */
public final class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final int rowNumber;
    private final int numberInRow;
    private final SeatCategory category;

    public Seat(String id, int rowNumber, int numberInRow, SeatCategory category) {
        this.id = Objects.requireNonNull(id, "id");
        this.rowNumber = rowNumber;
        this.numberInRow = numberInRow;
        this.category = Objects.requireNonNull(category, "category");
    }

    public String id() {
        return id;
    }

    public int rowNumber() {
        return rowNumber;
    }

    public int numberInRow() {
        return numberInRow;
    }

    public SeatCategory category() {
        return category;
    }

    /** Односимвольне позначення категорії для текстової схеми зали. */
    public char shortLabel() {
        return switch (category) {
            case STANDARD -> 'S';
            case PREMIUM -> 'P';
            case VIP -> 'V';
        };
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Seat seat)) {
            return false;
        }
        return id.equals(seat.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}
