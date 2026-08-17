package ua.edu.fczi.ticketbooking.service;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import java.time.LocalDateTime;

import ua.edu.fczi.ticketbooking.event.DomainEvent;
import ua.edu.fczi.ticketbooking.event.EventKind;
import ua.edu.fczi.ticketbooking.exception.InvalidOperationException;
import ua.edu.fczi.ticketbooking.exception.SeatUnavailableException;
import ua.edu.fczi.ticketbooking.factory.EventFactoryProvider;
import ua.edu.fczi.ticketbooking.memento.BookingMemento;
import ua.edu.fczi.ticketbooking.memento.MementoCaretaker;
import ua.edu.fczi.ticketbooking.model.Booking;
import ua.edu.fczi.ticketbooking.model.Customer;
import ua.edu.fczi.ticketbooking.model.ElectronicTicket;
import ua.edu.fczi.ticketbooking.model.EventType;
import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.Seat;
import ua.edu.fczi.ticketbooking.model.TicketEvent;
import ua.edu.fczi.ticketbooking.observer.EventPublisher;
import ua.edu.fczi.ticketbooking.repository.SystemRepository;

/**
 * Основний сервіс: бронювання місць, оплата, скасування, завершення строку
 * дії броні та збереження/відновлення стану системи.
 */
public final class BookingService {

    private static final Duration RESERVATION_TTL = Duration.ofMinutes(15);

    private final SystemRepository repository;
    private final PaymentGateway paymentGateway;
    private final EventPublisher publisher;
    private final MementoCaretaker caretaker = new MementoCaretaker();
    private final AtomicLong bookingCounter = new AtomicLong(1);
    private final AtomicLong ticketCounter = new AtomicLong(1);

    public BookingService(SystemRepository repository, PaymentGateway paymentGateway, EventPublisher publisher) {
        this.repository = repository;
        this.paymentGateway = paymentGateway;
        this.publisher = publisher;
    }

    /** Реєструє нового користувача та сповіщає спостерігачів. */
    public Customer registerCustomer(String id, String fullName, String email) {
        Customer customer = new Customer(id, fullName, email);
        repository.addCustomer(customer);
        publisher.publish(new DomainEvent(EventKind.CUSTOMER_REGISTERED,
                "Зареєстровано користувача " + id, Map.of()));
        return customer;
    }

    /** Створює подію потрібного типу через фабрику (Factory Method) та реєструє її у сховищі. */
    public TicketEvent createEvent(EventType type, String id, String title, LocalDateTime startsAt, Hall hall) {
        TicketEvent event = EventFactoryProvider.forType(type).create(id, title, startsAt, hall);
        repository.addEvent(event);
        publisher.publish(new DomainEvent(EventKind.EVENT_CREATED,
                "Створено подію " + id, Map.of("type", type)));
        return event;
    }

    /** Завершує прострочені бронювання, після чого резервує вказані місця. */
    public Booking reserve(String customerId, String eventId, Set<String> seatIds) {
        expireOverdueBookings();

        repository.getCustomer(customerId);
        TicketEvent event = repository.getEvent(eventId);

        if (seatIds.isEmpty()) {
            throw new InvalidOperationException("Потрібно обрати хоча б одне місце");
        }

        BigDecimal total = BigDecimal.ZERO;
        Set<String> orderedSeats = new LinkedHashSet<>();
        for (String seatId : seatIds) {
            Seat seat = event.hall().seat(seatId);
            if (seat == null) {
                throw new SeatUnavailableException("У залі немає місця " + seatId);
            }
            if (!isSeatAvailable(eventId, seatId)) {
                throw new SeatUnavailableException("Місце " + seatId + " вже зайняте");
            }
            total = total.add(event.priceFor(seat));
            orderedSeats.add(seatId);
        }

        String bookingId = "B-" + String.format("%08d", bookingCounter.getAndIncrement());
        Instant now = Instant.now();
        Booking booking = new Booking(bookingId, customerId, eventId, orderedSeats, total, now, now.plus(RESERVATION_TTL));
        repository.addBooking(booking);

        Map<String, Object> attrs = new LinkedHashMap<>();
        attrs.put("eventId", eventId);
        attrs.put("seatCount", orderedSeats.size());
        attrs.put("total", total);
        publisher.publish(new DomainEvent(EventKind.BOOKING_CREATED,
                "Створено бронювання " + bookingId, attrs));

        return booking;
    }

    /** Перевіряє доступність оплати, знімає кошти і формує електронні квитки. */
    public List<ElectronicTicket> pay(String bookingId) {
        Booking booking = repository.getBooking(bookingId);
        TicketEvent event = repository.getEvent(booking.eventId());

        BookingMemento beforePayment = booking.createMemento();
        try {
            PaymentReceipt receipt = paymentGateway.pay(booking.id(), booking.total());
            List<ElectronicTicket> tickets = createTickets(booking, event);
            booking.markPaid(receipt.transactionId(), tickets);

            Map<String, Object> attrs = new LinkedHashMap<>();
            attrs.put("ticketCount", tickets.size());
            attrs.put("transactionId", receipt.transactionId());
            publisher.publish(new DomainEvent(EventKind.BOOKING_PAID,
                    "Оплачено бронювання " + bookingId, attrs));

            return tickets;
        } catch (RuntimeException exception) {
            booking.restore(beforePayment);
            throw exception;
        }
    }

    /** Скасовує активне бронювання. */
    public void cancel(String bookingId) {
        Booking booking = repository.getBooking(bookingId);
        booking.cancel();
        publisher.publish(new DomainEvent(EventKind.BOOKING_CANCELLED,
                "Скасовано бронювання " + bookingId, Map.of()));
    }

    /** Проходить усі бронювання і переводить прострочені у стан EXPIRED. */
    public int expireOverdueBookings() {
        int expiredCount = 0;
        Instant now = Instant.now();
        for (Booking booking : repository.bookings()) {
            if (booking.expireAt(now)) {
                expiredCount++;
                publisher.publish(new DomainEvent(EventKind.BOOKING_EXPIRED,
                        "Термін бронювання " + booking.id() + " минув", Map.of()));
            }
        }
        return expiredCount;
    }

    /** Місце вважається недоступним, якщо існує активне (RESERVED/PAID) бронювання на нього. */
    public boolean isSeatAvailable(String eventId, String seatId) {
        for (Booking booking : repository.bookings()) {
            if (booking.eventId().equals(eventId) && booking.blocksSeat() && booking.seatIds().contains(seatId)) {
                return false;
            }
        }
        return true;
    }

    public Set<String> occupiedSeats(String eventId) {
        Set<String> occupied = new LinkedHashSet<>();
        for (Booking booking : repository.bookings()) {
            if (booking.eventId().equals(eventId) && booking.blocksSeat()) {
                occupied.addAll(booking.seatIds());
            }
        }
        return occupied;
    }

    public void saveState(Path file) throws java.io.IOException {
        caretaker.save(repository.createMemento(), file);
        publisher.publish(new DomainEvent(EventKind.STATE_SAVED, "Стан збережено у " + file, Map.of()));
    }

    public void loadState(Path file) throws java.io.IOException {
        repository.restore(caretaker.load(file));
        publisher.publish(new DomainEvent(EventKind.STATE_LOADED, "Стан відновлено з " + file, Map.of()));
    }

    private List<ElectronicTicket> createTickets(Booking booking, TicketEvent event) {
        List<ElectronicTicket> tickets = new ArrayList<>();
        for (String seatId : booking.seatIds()) {
            Seat seat = event.hall().seat(seatId);
            String number = "T-" + String.format("%09d", ticketCounter.getAndIncrement());
            tickets.add(new ElectronicTicket(number, event.id(), seatId, event.priceFor(seat)));
        }
        return tickets;
    }
}
