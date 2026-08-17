package ua.edu.fczi.ticketbooking.app;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import ua.edu.fczi.ticketbooking.model.EventType;
import ua.edu.fczi.ticketbooking.model.Hall;
import ua.edu.fczi.ticketbooking.model.Seat;
import ua.edu.fczi.ticketbooking.model.SeatCategory;
import ua.edu.fczi.ticketbooking.model.TicketEvent;
import ua.edu.fczi.ticketbooking.service.BookingService;

/** Наповнює систему демонстраційними користувачами, залами та подіями. */
public final class DemoData {
    private DemoData() {
    }

    public static void seed(BookingService service) {
        service.registerCustomer("U-1", "Георгій Лаптєв", "george.laptiev@example.com");
        service.registerCustomer("U-2", "Андрій Куляк", "andrii.kuliak@example.com");

        Hall cinemaHall = buildHall("H-1", "Кінозала № 1");
        Hall theatreHall = buildHall("H-2", "Велика театральна зала");
        Hall concertHall = buildHall("H-3", "Концертна зала");

        TicketEvent cinema = service.createEvent(EventType.CINEMA, "E-101",
                "Дюна: Частина друга", LocalDateTime.now().plusDays(1), cinemaHall);
        setPrices(cinema);

        TicketEvent theatre = service.createEvent(EventType.THEATRE, "E-102",
                "Лісова пісня", LocalDateTime.now().plusDays(2), theatreHall);
        setPrices(theatre);

        TicketEvent concert = service.createEvent(EventType.CONCERT, "E-103",
                "Симфонічний вечір", LocalDateTime.now().plusDays(3), concertHall);
        setPrices(concert);
    }

    private static Hall buildHall(String id, String name) {
        Hall hall = new Hall(id, name);
        for (int row = 1; row <= 4; row++) {
            SeatCategory category = row == 1 ? SeatCategory.VIP
                    : row <= 3 ? SeatCategory.PREMIUM
                    : SeatCategory.STANDARD;
            for (int num = 1; num <= 4; num++) {
                String seatId = "R" + row + "-0" + num;
                hall.addSeat(new Seat(seatId, row, num, category));
            }
        }
        return hall;
    }

    private static void setPrices(TicketEvent event) {
        event.setPrice(SeatCategory.STANDARD, new BigDecimal("150"));
        event.setPrice(SeatCategory.PREMIUM, new BigDecimal("260"));
        event.setPrice(SeatCategory.VIP, new BigDecimal("400"));
    }
}
