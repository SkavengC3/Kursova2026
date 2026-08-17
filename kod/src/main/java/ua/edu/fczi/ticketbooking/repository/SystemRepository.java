package ua.edu.fczi.ticketbooking.repository;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import ua.edu.fczi.ticketbooking.exception.NotFoundException;
import ua.edu.fczi.ticketbooking.model.Booking;
import ua.edu.fczi.ticketbooking.model.Customer;
import ua.edu.fczi.ticketbooking.model.TicketEvent;

/**
 * Централізоване сховище користувачів, подій і бронювань.
 * Реалізує патерн Singleton через відкладену ініціалізацію (Initialization-on-demand holder).
 */
public final class SystemRepository {

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, TicketEvent> events = new LinkedHashMap<>();
    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    private SystemRepository() {
    }

    private static final class Holder {
        private static final SystemRepository INSTANCE = new SystemRepository();
    }

    public static SystemRepository getInstance() {
        return Holder.INSTANCE;
    }

    // ---- customers ----
    public void addCustomer(Customer customer) {
        if (customers.containsKey(customer.id())) {
            throw new IllegalArgumentException("Користувач із таким ідентифікатором уже існує: " + customer.id());
        }
        customers.put(customer.id(), customer);
    }

    public Customer getCustomer(String id) {
        Customer customer = customers.get(id);
        if (customer == null) {
            throw new NotFoundException("Користувача не знайдено: " + id);
        }
        return customer;
    }

    public Collection<Customer> customers() {
        return java.util.Collections.unmodifiableCollection(customers.values());
    }

    // ---- events ----
    public void addEvent(TicketEvent event) {
        if (events.containsKey(event.id())) {
            throw new IllegalArgumentException("Подію з таким ідентифікатором уже додано: " + event.id());
        }
        events.put(event.id(), event);
    }

    public TicketEvent getEvent(String id) {
        TicketEvent event = events.get(id);
        if (event == null) {
            throw new NotFoundException("Подію не знайдено: " + id);
        }
        return event;
    }

    public Collection<TicketEvent> events() {
        return java.util.Collections.unmodifiableCollection(events.values());
    }

    // ---- bookings ----
    public void addBooking(Booking booking) {
        if (bookings.containsKey(booking.id())) {
            throw new IllegalArgumentException("Бронювання з таким ідентифікатором уже існує: " + booking.id());
        }
        bookings.put(booking.id(), booking);
    }

    public Booking getBooking(String id) {
        Booking booking = bookings.get(id);
        if (booking == null) {
            throw new NotFoundException("Бронювання не знайдено: " + id);
        }
        return booking;
    }

    public Collection<Booking> bookings() {
        return java.util.Collections.unmodifiableCollection(bookings.values());
    }

    public void clear() {
        customers.clear();
        events.clear();
        bookings.clear();
    }

    // ---- Memento ----
    public RepositoryMemento createMemento() {
        return new RepositoryMemento(
                new LinkedHashMap<>(customers),
                new LinkedHashMap<>(events),
                new LinkedHashMap<>(bookings));
    }

    public void restore(RepositoryMemento memento) {
        customers.clear();
        customers.putAll(memento.customers);
        events.clear();
        events.putAll(memento.events);
        bookings.clear();
        bookings.putAll(memento.bookings);
    }

    /** Знімок усіх трьох колекцій сховища для довготривалого збереження. */
    public static final class RepositoryMemento implements Serializable {
        private static final long serialVersionUID = 1L;

        private final Map<String, Customer> customers;
        private final Map<String, TicketEvent> events;
        private final Map<String, Booking> bookings;

        private RepositoryMemento(Map<String, Customer> customers, Map<String, TicketEvent> events,
                                   Map<String, Booking> bookings) {
            this.customers = customers;
            this.events = events;
            this.bookings = bookings;
        }
    }
}
