import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Hotel Reservation System
 * A comprehensive system for managing hotel rooms, reservations, and bookings.
 */

// ==================== ENUMS ====================
enum RoomType {
    STANDARD(100.0, "Standard", "Basic amenities, queen bed"),
    DELUXE(200.0, "Deluxe", "Premium amenities, king bed, city view"),
    SUITE(350.0, "Suite", "Luxury suite, living area, ocean view");

    private final double pricePerNight;
    private final String displayName;
    private final String description;

    RoomType(double price, String displayName, String description) {
        this.pricePerNight = price;
        this.displayName = displayName;
        this.description = description;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}

enum BookingStatus {
    CONFIRMED, CANCELLED, COMPLETED
}

enum PaymentStatus {
    PENDING, PAID, REFUNDED
}

// ==================== MODEL CLASSES ====================
class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    private String roomId;
    private RoomType type;
    private int floor;
    private boolean isAvailable;
    private List<LocalDate> bookedDates;

    public Room(String roomId, RoomType type, int floor) {
        this.roomId = roomId;
        this.type = type;
        this.floor = floor;
        this.isAvailable = true;
        this.bookedDates = new ArrayList<>();
    }

    // Getters
    public String getRoomId() {
        return roomId;
    }

    public RoomType getType() {
        return type;
    }

    public int getFloor() {
        return floor;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public List<LocalDate> getBookedDates() {
        return bookedDates;
    }

    public boolean isAvailable(LocalDate checkIn, LocalDate checkOut) {
        for (LocalDate date = checkIn; date.isBefore(checkOut); date = date.plusDays(1)) {
            if (bookedDates.contains(date))
                return false;
        }
        return true;
    }

    public void bookDates(LocalDate checkIn, LocalDate checkOut) {
        for (LocalDate date = checkIn; date.isBefore(checkOut); date = date.plusDays(1)) {
            if (!bookedDates.contains(date)) {
                bookedDates.add(date);
            }
        }
        updateAvailability();
    }

    public void cancelDates(LocalDate checkIn, LocalDate checkOut) {
        bookedDates.removeIf(date -> !date.isBefore(checkIn) && date.isBefore(checkOut));
        updateAvailability();
    }

    private void updateAvailability() {
        isAvailable = bookedDates.isEmpty() || bookedDates.stream()
                .noneMatch(d -> d.isAfter(LocalDate.now()));
    }

    @Override
    public String toString() {
        return String.format("Room[%s] - %s (Floor %d) - $%.2f/night",
                roomId, type.getDisplayName(), floor, type.getPricePerNight());
    }
}

class Guest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String guestId;
    private String name;
    private String email;
    private String phone;

    public Guest(String guestId, String name, String email, String phone) {
        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getGuestId() {
        return guestId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return String.format("Guest: %s | Email: %s | Phone: %s", name, email, phone);
    }
}

class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String paymentId;
    private double amount;
    private PaymentStatus status;
    private LocalDate paymentDate;
    private String cardNumber;
    private String cardHolder;

    public Payment(String paymentId, double amount, String cardNumber, String cardHolder) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.paymentDate = LocalDate.now();
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
    }

    public boolean processPayment() {
        // Simulate payment processing
        if (cardNumber.length() >= 13 && cardNumber.length() <= 19) {
            this.status = PaymentStatus.PAID;
            return true;
        }
        return false;
    }

    public boolean refund() {
        if (status == PaymentStatus.PAID) {
            this.status = PaymentStatus.REFUNDED;
            return true;
        }
        return false;
    }

    public String getMaskedCard() {
        return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }
}

class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    private String reservationId;
    private Room room;
    private Guest guest;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingStatus status;
    private Payment payment;
    private LocalDate createdAt;

    public Reservation(String reservationId, Room room, Guest guest,
            LocalDate checkIn, LocalDate checkOut, Payment payment) {
        this.reservationId = reservationId;
        this.room = room;
        this.guest = guest;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = BookingStatus.CONFIRMED;
        this.payment = payment;
        this.createdAt = LocalDate.now();
    }

    public long getNumberOfNights() {
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double calculateTotal() {
        return room.getType().getPricePerNight() * getNumberOfNights();
    }

    public boolean cancel() {
        if (status == BookingStatus.CONFIRMED && checkIn.isAfter(LocalDate.now())) {
            status = BookingStatus.CANCELLED;
            payment.refund();
            room.cancelDates(checkIn, checkOut);
            return true;
        }
        return false;
    }

    // Getters
    public String getReservationId() {
        return reservationId;
    }

    public Room getRoom() {
        return room;
    }

    public Guest getGuest() {
        return guest;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }
}

// ==================== DATA MANAGER ====================
class HotelDataManager {
    private static final String ROOMS_FILE = "hotel_rooms.dat";
    private static final String RESERVATIONS_FILE = "hotel_reservations.dat";

    public static void saveRooms(List<Room> rooms) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ROOMS_FILE))) {
            oos.writeObject(rooms);
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Room> loadRooms() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ROOMS_FILE))) {
            return (List<Room>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveReservations(List<Reservation> reservations) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RESERVATIONS_FILE))) {
            oos.writeObject(reservations);
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Reservation> loadReservations() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RESERVATIONS_FILE))) {
            return (List<Reservation>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}

// ==================== HOTEL SYSTEM ====================
public class HotelReservationSystem {
    private List<Room> rooms;
    private List<Reservation> reservations;
    private Scanner scanner;
    private int reservationCounter;

    public HotelReservationSystem() {
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        this.reservationCounter = 1000;
        loadData();
    }

    private void loadData() {
        rooms = HotelDataManager.loadRooms();
        reservations = HotelDataManager.loadReservations();

        if (rooms.isEmpty()) {
            initializeDefaultRooms();
        }

        // Update reservation counter
        for (Reservation r : reservations) {
            int num = Integer.parseInt(r.getReservationId().replace("RES", ""));
            if (num >= reservationCounter) {
                reservationCounter = num + 1;
            }
        }
    }

    private void initializeDefaultRooms() {
        // Standard rooms (100-199)
        for (int i = 1; i <= 5; i++) {
            rooms.add(new Room("STD" + i, RoomType.STANDARD, 1));
        }
        // Deluxe rooms (200-299)
        for (int i = 1; i <= 4; i++) {
            rooms.add(new Room("DLX" + i, RoomType.DELUXE, 2));
        }
        // Suite rooms (300-399)
        for (int i = 1; i <= 2; i++) {
            rooms.add(new Room("STE" + i, RoomType.SUITE, 3));
        }
        HotelDataManager.saveRooms(rooms);
    }

    public void saveData() {
        HotelDataManager.saveRooms(rooms);
        HotelDataManager.saveReservations(reservations);
    }

    // ==================== ROOM SEARCH ====================
    public void searchRooms() {
        System.out.println("\n=== SEARCH ROOMS ===");
        System.out.println("1. Search by Room Type");
        System.out.println("2. Search by Date Range");
        System.out.println("3. Search by Price Range");
        System.out.println("4. View All Available Rooms");
        System.out.print("Choose option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1 -> searchByType();
            case 2 -> searchByDate();
            case 3 -> searchByPrice();
            case 4 -> viewAllRooms();
            default -> System.out.println("Invalid option!");
        }
    }

    private void searchByType() {
        System.out.println("\nAvailable Room Types:");
        for (RoomType type : RoomType.values()) {
            System.out.printf("- %s: $%.2f/night - %s%n",
                    type.getDisplayName(), type.getPricePerNight(), type.getDescription());
        }
        System.out.print("Enter room type (STANDARD/DELUXE/SUITE): ");
        String typeInput = scanner.nextLine().toUpperCase();

        try {
            RoomType type = RoomType.valueOf(typeInput);
            List<Room> available = rooms.stream()
                    .filter(r -> r.getType() == type && r.isAvailable())
                    .toList();

            if (available.isEmpty()) {
                System.out.println("No rooms available of type: " + type.getDisplayName());
            } else {
                System.out.println("\nAvailable " + type.getDisplayName() + " Rooms:");
                available.forEach(System.out::println);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid room type!");
        }
    }

    private void searchByDate() {
        LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");

        if (!checkIn.isBefore(checkOut)) {
            System.out.println("Check-out must be after check-in!");
            return;
        }

        List<Room> available = rooms.stream()
                .filter(r -> r.isAvailable(checkIn, checkOut))
                .toList();

        if (available.isEmpty()) {
            System.out.println("No rooms available for selected dates.");
        } else {
            System.out.println("\nAvailable Rooms:");
            available.forEach(r -> {
                long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
                System.out.printf("%s - $%.2f total for %d nights%n",
                        r, r.getType().getPricePerNight() * nights, nights);
            });
        }
    }

    private void searchByPrice() {
        System.out.print("Max price per night: $");
        double maxPrice = scanner.nextDouble();
        scanner.nextLine();

        List<Room> available = rooms.stream()
                .filter(r -> r.getType().getPricePerNight() <= maxPrice && r.isAvailable())
                .toList();

        if (available.isEmpty()) {
            System.out.println("No rooms within price range.");
        } else {
            System.out.println("\nRooms within $" + maxPrice + ":");
            available.forEach(System.out::println);
        }
    }

    private void viewAllRooms() {
        System.out.println("\n=== ALL ROOMS ===");
        for (Room room : rooms) {
            System.out.printf("%s | Booked: %d dates%n",
                    room, room.getBookedDates().size());
        }
    }

    // ==================== MAKE RESERVATION ====================
    public void makeReservation() {
        System.out.println("\n=== MAKE RESERVATION ===");

        // Get guest details
        System.out.print("Guest Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        Guest guest = new Guest("G" + System.currentTimeMillis(), name, email, phone);

        // Get dates
        LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");

        if (!checkIn.isBefore(checkOut) || checkIn.isBefore(LocalDate.now())) {
            System.out.println("Invalid dates! Check-out must be after check-in, and check-in must be in the future.");
            return;
        }

        // Find available rooms
        List<Room> availableRooms = rooms.stream()
                .filter(r -> r.isAvailable(checkIn, checkOut))
                .toList();

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for selected dates.");
            return;
        }

        // Display available rooms
        System.out.println("\nAvailable Rooms:");
        for (int i = 0; i < availableRooms.size(); i++) {
            Room r = availableRooms.get(i);
            long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
            System.out.printf("%d. %s - $%.2f/night (Total: $%.2f)%n",
                    i + 1, r.getRoomId(), r.getType().getPricePerNight(),
                    r.getType().getPricePerNight() * nights);
        }

        System.out.print("Select room (number): ");
        int roomChoice = scanner.nextInt();
        scanner.nextLine();

        if (roomChoice < 1 || roomChoice > availableRooms.size()) {
            System.out.println("Invalid selection!");
            return;
        }

        Room selectedRoom = availableRooms.get(roomChoice - 1);
        double totalAmount = selectedRoom.getType().getPricePerNight() *
                java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);

        // Payment
        System.out.println("\n=== PAYMENT ===");
        System.out.printf("Total Amount: $%.2f%n", totalAmount);
        System.out.print("Card Number: ");
        String cardNumber = scanner.nextLine().replaceAll("\\s", "");
        System.out.print("Card Holder Name: ");
        String cardHolder = scanner.nextLine();

        Payment payment = new Payment("PAY" + System.currentTimeMillis(),
                totalAmount, cardNumber, cardHolder);

        if (payment.processPayment()) {
            String resId = "RES" + reservationCounter++;
            Reservation reservation = new Reservation(resId, selectedRoom, guest,
                    checkIn, checkOut, payment);

            selectedRoom.bookDates(checkIn, checkOut);
            reservations.add(reservation);
            saveData();

            System.out.println("\n✓ Reservation Confirmed!");
            displayBookingDetails(reservation);
        } else {
            System.out.println("Payment failed! Please check card details.");
        }
    }

    // ==================== CANCEL RESERVATION ====================
    public void cancelReservation() {
        System.out.println("\n=== CANCEL RESERVATION ===");
        System.out.print("Enter Reservation ID: ");
        String resId = scanner.nextLine().toUpperCase();

        Reservation reservation = reservations.stream()
                .filter(r -> r.getReservationId().equals(resId))
                .findFirst()
                .orElse(null);

        if (reservation == null) {
            System.out.println("Reservation not found!");
            return;
        }

        if (reservation.getStatus() != BookingStatus.CONFIRMED) {
            System.out.println("Reservation is not active!");
            return;
        }

        if (reservation.getCheckIn().isBefore(LocalDate.now())) {
            System.out.println("Cannot cancel past reservations!");
            return;
        }

        System.out.println("\nReservation Details:");
        displayBookingDetails(reservation);
        System.out.printf("Refund Amount: $%.2f%n", reservation.getPayment().getAmount());

        System.out.print("Confirm cancellation? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            reservation.cancel();
            saveData();
            System.out.println("✓ Reservation cancelled! Refund initiated.");
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    // ==================== VIEW BOOKING DETAILS ====================
    public void viewBookingDetails() {
        System.out.println("\n=== VIEW BOOKING DETAILS ===");
        System.out.print("Enter Reservation ID: ");
        String resId = scanner.nextLine().toUpperCase();

        Reservation reservation = reservations.stream()
                .filter(r -> r.getReservationId().equals(resId))
                .findFirst()
                .orElse(null);

        if (reservation == null) {
            System.out.println("Reservation not found!");
            return;
        }

        displayBookingDetails(reservation);
    }

    public void displayBookingDetails(Reservation reservation) {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║            BOOKING CONFIRMATION                      ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf("║ Reservation ID: %-35s ║%n", reservation.getReservationId());
        System.out.printf("║ Status: %-40s ║%n", reservation.getStatus());
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║ GUEST INFORMATION                                    ║");
        System.out.printf("║ Name: %-42s ║%n", reservation.getGuest().getName());
        System.out.printf("║ Email: %-41s ║%n", reservation.getGuest().getEmail());
        System.out.printf("║ Phone: %-41s ║%n", reservation.getGuest().getPhone());
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║ ROOM INFORMATION                                     ║");
        System.out.printf("║ Room ID: %-41s ║%n", reservation.getRoom().getRoomId());
        System.out.printf("║ Room Type: %-39s ║%n", reservation.getRoom().getType().getDisplayName());
        System.out.printf("║ Floor: %-42d ║%n", reservation.getRoom().getFloor());
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║ STAY DETAILS                                         ║");
        System.out.printf("║ Check-in:  %-39s ║%n", reservation.getCheckIn());
        System.out.printf("║ Check-out: %-39s ║%n", reservation.getCheckOut());
        System.out.printf("║ Nights: %-41d ║%n", reservation.getNumberOfNights());
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║ PAYMENT INFORMATION                                  ║");
        System.out.printf("║ Payment ID: %-38s ║%n", reservation.getPayment().getPaymentId());
        System.out.printf("║ Amount: $%-40s ║%n", String.format("%.2f", reservation.getPayment().getAmount()));
        System.out.printf("║ Payment Status: %-35s ║%n", reservation.getPayment().getStatus());
        System.out.printf("║ Card: %-42s ║%n", reservation.getPayment().getMaskedCard());
        System.out.printf("║ Paid On: %-40s ║%n", reservation.getPayment().getPaymentDate());
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    // ==================== MANAGE RESERVATIONS ====================
    public void viewAllReservations() {
        System.out.println("\n=== ALL RESERVATIONS ===");
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        for (Reservation r : reservations) {
            System.out.printf("%s | %s | %s -> %s | Status: %s%n",
                    r.getReservationId(),
                    r.getGuest().getName(),
                    r.getCheckIn(),
                    r.getCheckOut(),
                    r.getStatus());
        }
    }

    public void viewMyReservations() {
        System.out.println("\n=== MY RESERVATIONS ===");
        System.out.print("Enter guest email: ");
        String email = scanner.nextLine();

        List<Reservation> guestReservations = reservations.stream()
                .filter(r -> r.getGuest().getEmail().equalsIgnoreCase(email))
                .toList();

        if (guestReservations.isEmpty()) {
            System.out.println("No reservations found for this email.");
            return;
        }

        for (Reservation r : guestReservations) {
            displayBookingDetails(r);
            System.out.println();
        }
    }

    // ==================== UTILITY ====================
    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String dateStr = scanner.nextLine();
        return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    // ==================== MAIN MENU ====================
    public void displayMenu() {
        System.out.println("""


                        HOTEL RESERVATION SYSTEM

                 1. Search Rooms
                  2. Make a Reservation
                  3. Cancel Reservation
                  4. View Booking Details
                  5. View My Reservations
                  6. View All Reservations (Admin)
                  7. Room Availability Overview
                  0. Exit

                """);
        System.out.print("Enter your choice: ");
    }

    public void run() {
        int choice;
        do {
            displayMenu();
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> searchRooms();
                case 2 -> makeReservation();
                case 3 -> cancelReservation();
                case 4 -> viewBookingDetails();
                case 5 -> viewMyReservations();
                case 6 -> viewAllReservations();
                case 7 -> viewAllRooms();
                case 0 -> {
                    saveData();
                    System.out.println("Thank you for using Hotel Reservation System!");
                }
                default -> System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    public static void main(String[] args) {
        HotelReservationSystem system = new HotelReservationSystem();
        system.run();
    }
}
