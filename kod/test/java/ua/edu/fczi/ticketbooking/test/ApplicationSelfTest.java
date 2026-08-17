package ua.edu.fczi.ticketbooking.test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import ua.edu.fczi.ticketbooking.event.EventKind;
import ua.edu.fczi.ticketbooking.exception.SeatUnavailableException;
import ua.edu.fczi.ticketbooking.memento.BookingMemento;
import ua.edu.fczi.ticketbooking.model.Booking;
import ua.edu.fczi.ticketbooking.model.BookingStatus;
import ua.edu.fczi.ticketbooking.model.ElectronicTicket;
import ua.edu.fczi.ticketbooking.model.EventType;
import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.Seat;
import ua.edu.fczi.ticketbooking.model.SeatCategory;
import ua.edu.fczi.ticketbooking.model.TicketEvent;
import ua.edu.fczi.ticketbooking.observer.AuditLogObserver;
import ua.edu.fczi.ticketbooking.observer.EventPublisher;
import ua.edu.fczi.ticketbooking.observer.StatisticsObserver;
import ua.edu.fczi.ticketbooking.repository.SystemRepository;
import ua.edu.fczi.ticketbooking.service.BookingService;
import ua.edu.fczi.ticketbooking.service.DemoPaymentGateway;

/**
 * Автоматичні перевірки основних сценаріїв без стороннього тестового
 * фреймворку. Запускається командою {@code ./test.sh}.
 */
public final class ApplicationSelfTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testSingletonReturnsSameInstance();
        testFactoryCreatesCorrectType();
        testReserveTwoFreeSeats();
        testReserveOccupiedSeatFails();
        testPayActiveBooking();
        testObserverUpdatesStatistics();
        testMementoRestoresBookingState();
        testSaveAndLoadState();

        System.out.println();
        System.out.println("Усі автоматичні перевірки успішно виконано (" + passed + ").");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("ПОМИЛКА: " + message);
        }
        passed++;
    }

    private static Hall sampleHall() {
        Hall hall = new Hall("H-T", "Тестова зала");
        hall.addSeat(new Seat("R1-01", 1, 1, SeatCategory.VIP));
        hall.addSeat(new Seat("R2-01", 2, 1, SeatCategory.PREMIUM));
        hall.addSeat(new Seat("R2-02", 2, 2, SeatCategory.PREMIUM));
        hall.addSeat(new Seat("R4-01", 4, 1, SeatCategory.STANDARD));
        return hall;
    }

    private static BookingService freshService(SystemRepository repository) {
        repository.clear();
        EventPublisher publisher = new EventPublisher();
        return new BookingService(repository, new DemoPaymentGateway(), publisher);
    }

    private static void testSingletonReturnsSameInstance() {
        SystemRepository a = SystemRepository.getInstance();
        SystemRepository b = SystemRepository.getInstance();
        require(a == b, "getInstance() має повертати той самий об'єкт");
    }

    private static void testFactoryCreatesCorrectType() {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T1", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        require(event.type() == EventType.CINEMA, "Тип події, створеної фабрикою, має дорівнювати CINEMA");
    }

    private static void testReserveTwoFreeSeats() {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T2", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.PREMIUM, new BigDecimal("250"));

        Set<String> seats = new LinkedHashSet<>(List.of("R2-01", "R2-02"));
        Booking booking = service.reserve("U-T", "E-T2", seats);

        require(booking.status() == BookingStatus.RESERVED, "Нове бронювання має бути у статусі RESERVED");
        require(booking.total().compareTo(new BigDecimal("500")) == 0,
                "Сума бронювання двох місць по 250 грн має дорівнювати 500 грн");
    }

    private static void testReserveOccupiedSeatFails() {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T3", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.VIP, new BigDecimal("400"));

        service.reserve("U-T", "E-T3", Set.of("R1-01"));
        boolean thrown = false;
        try {
            service.reserve("U-T", "E-T3", Set.of("R1-01"));
        } catch (SeatUnavailableException expected) {
            thrown = true;
        }
        require(thrown, "Повторне бронювання зайнятого місця має завершуватися винятком");
    }

    private static void testPayActiveBooking() {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T4", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.PREMIUM, new BigDecimal("250"));

        Booking booking = service.reserve("U-T", "E-T4", Set.of("R2-01", "R2-02"));
        List<ElectronicTicket> tickets = service.pay(booking.id());

        require(booking.status() == BookingStatus.PAID, "Після оплати статус бронювання має бути PAID");
        require(tickets.size() == 2, "Для двох місць мають створюватися два електронні квитки");
    }

    private static void testObserverUpdatesStatistics() {
        SystemRepository repository = SystemRepository.getInstance();
        repository.clear();
        EventPublisher publisher = new EventPublisher();
        StatisticsObserver statistics = new StatisticsObserver();
        AuditLogObserver auditLog = new AuditLogObserver();
        publisher.subscribe(statistics);
        publisher.subscribe(auditLog);
        BookingService service = new BookingService(repository, new DemoPaymentGateway(), publisher);

        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T5", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.STANDARD, new BigDecimal("150"));
        Booking booking = service.reserve("U-T", "E-T5", Set.of("R4-01"));
        service.pay(booking.id());

        require(statistics.countOf(EventKind.BOOKING_CREATED) >= 1, "Лічильник BOOKING_CREATED має збільшитися");
        require(statistics.countOf(EventKind.BOOKING_PAID) >= 1, "Лічильник BOOKING_PAID має збільшитися");
        require(!auditLog.events().isEmpty(), "Журнал подій не повинен бути порожнім");
    }

    private static void testMementoRestoresBookingState() {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T6", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.STANDARD, new BigDecimal("150"));
        Booking booking = service.reserve("U-T", "E-T6", Set.of("R4-01"));

        BookingMemento snapshot = booking.createMemento();
        service.pay(booking.id());
        require(booking.status() == BookingStatus.PAID, "Перед відновленням статус має бути PAID");

        booking.restore(snapshot);
        require(booking.status() == BookingStatus.RESERVED, "Після відновлення знімка статус має повернутися до RESERVED");
        require(booking.tickets().isEmpty(), "Після відновлення знімка список квитків має бути порожнім");
    }

    private static void testSaveAndLoadState() throws Exception {
        SystemRepository repository = SystemRepository.getInstance();
        BookingService service = freshService(repository);
        service.registerCustomer("U-T", "Тест Тестович", "test@example.com");
        Hall hall = sampleHall();
        TicketEvent event = service.createEvent(EventType.CINEMA, "E-T7", "Тестовий сеанс",
                LocalDateTime.now().plusDays(1), hall);
        event.setPrice(SeatCategory.STANDARD, new BigDecimal("150"));
        service.reserve("U-T", "E-T7", Set.of("R4-01"));

        Path tempFile = Path.of("build", "test-state.bin");
        service.saveState(tempFile);

        int bookingsBefore = repository.bookings().size();
        repository.clear();
        require(repository.bookings().isEmpty(), "Після очищення сховище має бути порожнім");

        service.loadState(tempFile);
        require(repository.bookings().size() == bookingsBefore,
                "Після завантаження кількість бронювань має відповідати збереженій");
    }
}
