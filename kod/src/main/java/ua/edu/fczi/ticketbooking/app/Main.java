package ua.edu.fczi.ticketbooking.app;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import ua.edu.fczi.ticketbooking.exception.BookingException;
import ua.edu.fczi.ticketbooking.model.Booking;
import ua.edu.fczi.ticketbooking.model.ElectronicTicket;
import ua.edu.fczi.ticketbooking.model.TicketEvent;
import ua.edu.fczi.ticketbooking.observer.AuditLogObserver;
import ua.edu.fczi.ticketbooking.observer.EventPublisher;
import ua.edu.fczi.ticketbooking.observer.StatisticsObserver;
import ua.edu.fczi.ticketbooking.repository.SystemRepository;
import ua.edu.fczi.ticketbooking.service.BookingService;
import ua.edu.fczi.ticketbooking.service.DemoPaymentGateway;

/** Термінальний інтерфейс системи бронювання квитків. */
public final class Main {

    private static final Path STATE_FILE = Path.of("data", "state.bin");

    public static void main(String[] args) {
        SystemRepository repository = SystemRepository.getInstance();
        EventPublisher publisher = new EventPublisher();
        StatisticsObserver statistics = new StatisticsObserver();
        AuditLogObserver auditLog = new AuditLogObserver();
        publisher.subscribe(statistics);
        publisher.subscribe(auditLog);

        BookingService service = new BookingService(repository, new DemoPaymentGateway(), publisher);
        DemoData.seed(service);

        Scanner scanner = new Scanner(System.in);
        System.out.println("СИСТЕМА БРОНЮВАННЯ КВИТКІВ. Демонстраційний користувач: Георгій Лаптєв");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listEvents(repository);
                    case "2" -> showHallScheme(scanner, repository, service);
                    case "3" -> createBooking(scanner, repository, service);
                    case "4" -> viewBooking(scanner, repository);
                    case "5" -> payBooking(scanner, service);
                    case "6" -> cancelBooking(scanner, service);
                    case "7" -> showStatistics(statistics, auditLog);
                    case "8" -> saveState(service);
                    case "9" -> loadState(service);
                    case "0" -> running = false;
                    default -> System.out.println("Невідомий пункт меню.");
                }
            } catch (BookingException | IOException exception) {
                System.out.println("Помилка: " + exception.getMessage());
            }
        }
        System.out.println("Роботу завершено.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) Переглянути доступні події");
        System.out.println("2) Переглянути схему зали для події");
        System.out.println("3) Створити бронювання");
        System.out.println("4) Переглянути бронювання");
        System.out.println("5) Оплатити бронювання");
        System.out.println("6) Скасувати бронювання");
        System.out.println("7) Переглянути статистику й журнал подій");
        System.out.println("8) Зберегти стан системи");
        System.out.println("9) Відновити стан системи");
        System.out.println("0) Вихід");
        System.out.print("Ваш вибір: ");
    }

    private static void listEvents(SystemRepository repository) {
        System.out.println();
        System.out.println("== ДОСТУПНІ ПОДІЇ ==");
        for (TicketEvent event : repository.events()) {
            System.out.printf("%-6s | %-8s | %-22s | %s%n",
                    event.id(), typeLabel(event), event.title(), event.hall().name());
        }
    }

    private static String typeLabel(TicketEvent event) {
        return switch (event.type()) {
            case CINEMA -> "Кіно";
            case THEATRE -> "Театр";
            case CONCERT -> "Концерт";
        };
    }

    private static void showHallScheme(Scanner scanner, SystemRepository repository, BookingService service) {
        System.out.print("Ідентифікатор події: ");
        String eventId = scanner.nextLine().trim();
        TicketEvent event = repository.getEvent(eventId);
        Set<String> occupied = service.occupiedSeats(eventId);
        System.out.println();
        System.out.print(event.hall().renderScheme(occupied));
    }

    private static void createBooking(Scanner scanner, SystemRepository repository, BookingService service) {
        System.out.print("Ідентифікатор події: ");
        String eventId = scanner.nextLine().trim();
        repository.getEvent(eventId);
        System.out.print("Місця через кому (наприклад R2-01,R2-02): ");
        String[] seatIds = scanner.nextLine().trim().split("\\s*,\\s*");
        Set<String> seats = new LinkedHashSet<>(List.of(seatIds));
        Booking booking = service.reserve("U-1", eventId, seats);
        System.out.println();
        System.out.println("Бронювання " + booking.id() + " створено. Сума: " + booking.total() + " грн.");
        System.out.println("Номер бронювання: " + booking.id());
    }

    private static void viewBooking(Scanner scanner, SystemRepository repository) {
        System.out.print("Номер бронювання: ");
        String id = scanner.nextLine().trim();
        Booking booking = repository.getBooking(id);
        System.out.println(booking);
        for (ElectronicTicket ticket : booking.tickets()) {
            System.out.println("  " + ticket);
        }
    }

    private static void payBooking(Scanner scanner, BookingService service) {
        System.out.print("Номер бронювання: ");
        String id = scanner.nextLine().trim();
        List<ElectronicTicket> tickets = service.pay(id);
        System.out.println();
        System.out.println("Оплату проведено.");
        System.out.println("Електронні квитки:");
        tickets.forEach(t -> System.out.println(t));
    }

    private static void cancelBooking(Scanner scanner, BookingService service) {
        System.out.print("Номер бронювання: ");
        String id = scanner.nextLine().trim();
        service.cancel(id);
        System.out.println("Бронювання скасовано.");
    }

    private static void showStatistics(StatisticsObserver statistics, AuditLogObserver auditLog) {
        System.out.println();
        System.out.print(statistics.render());
        System.out.println("Останні події журналу:");
        auditLog.lastEvents(10).forEach(e -> System.out.println("  " + e));
    }

    private static void saveState(BookingService service) throws IOException {
        service.saveState(STATE_FILE);
        System.out.println("Стан збережено у файл " + STATE_FILE);
    }

    private static void loadState(BookingService service) throws IOException {
        service.loadState(STATE_FILE);
        System.out.println("Стан відновлено з файлу " + STATE_FILE);
    }
}
