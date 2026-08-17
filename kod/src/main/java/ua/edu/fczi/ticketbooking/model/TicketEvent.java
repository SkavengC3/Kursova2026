package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Абстрактна подія-захід (кіносеанс, вистава, концерт). Зберігає спільні
 * характеристики та таблицю цін за категоріями місць.
 */
public abstract class TicketEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final LocalDateTime startsAt;
    private final Hall hall;
    private final Map<SeatCategory, BigDecimal> prices = new EnumMap<>(SeatCategory.class);

    protected TicketEvent(String id, String title, LocalDateTime startsAt, Hall hall) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt");
        this.hall = Objects.requireNonNull(hall, "hall");
    }

    public abstract EventType type();

    public void setPrice(SeatCategory category, BigDecimal price) {
        prices.put(category, price);
    }

    public BigDecimal priceFor(Seat seat) {
        BigDecimal price = prices.get(seat.category());
        if (price == null) {
            throw new IllegalStateException("Не задано ціну для категорії " + seat.category());
        }
        return price;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public LocalDateTime startsAt() {
        return startsAt;
    }

    public Hall hall() {
        return hall;
    }

    @Override
    public String toString() {
        return id + " | " + title;
    }
}
