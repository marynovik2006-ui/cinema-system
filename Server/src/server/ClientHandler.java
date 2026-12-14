package server;

import db.DatabaseManager;
import service.*;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final AuthService authService;
    private final FilmService filmService;
    private final HallService hallService;
    private final SessionService sessionService;
    private final BookingService bookingService;
    private final ScheduleService scheduleService;
    private final PriceService priceService;
    private final StatsService statsService;

    private int currentUserId = -1;
    private String currentUsername = null;

    public ClientHandler(Socket socket, DatabaseManager dbManager) {
        this.socket = socket;
        this.authService = new AuthService(dbManager);
        this.filmService = new FilmService(dbManager);
        this.hallService = new HallService(dbManager);
        this.sessionService = new SessionService(dbManager);
        this.bookingService = new BookingService(dbManager);
        this.scheduleService = new ScheduleService(dbManager);
        this.priceService = new PriceService(dbManager);
        this.statsService = new StatsService(dbManager);
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            String command = in.readLine();
            System.out.println(" Получена команда: " + command);

            if (command == null) return;

            String response = processCommand(command);

            out.write(response); // ответ
            out.newLine();
            out.flush();

        } catch (IOException e) {
            System.out.println(" Ошибка: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException e) {}
        }
    }

    private String processCommand(String command) {
        System.out.println("🔧 Обработка команды: " + command);


        if (command.equals("GET_ALL_USERS")) {
            return authService.getAllUsers();
        }

        if (command.startsWith("ASSIGN_ROLE:")) {
            String[] parts = command.split(":", 3);
            if (parts.length >= 3) {
                try {
                    int userId = Integer.parseInt(parts[1]);
                    return authService.assignRole(userId, parts[2]);
                } catch (NumberFormatException e) {
                    return "INVALID_USER_ID";
                }
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("GET_ROLE:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                return authService.getUserRole(parts[1]);
            }
            return "UNKNOWN";
        }


        if (command.equals("GET_FILMS")) {
            return filmService.getAllFilms();
        }

        if (command.startsWith("ADD_FILM|")) {
            String[] parts = command.split("\\|");
            if (parts.length >= 6) {
                String title = parts[1];
                String description = parts[2];
                String genre = parts[3];
                int duration;
                try {
                    duration = Integer.parseInt(parts[4]);
                } catch (NumberFormatException e) {
                    return "INVALID_DURATION";
                }
                String ageRating = parts[5];
                return filmService.addFilm(title, description, genre, duration, ageRating);
            }
            return "INVALID_COMMAND";
        }


        if (command.startsWith("GET_SESSIONS:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                try {
                    int filmId = Integer.parseInt(parts[1]);
                    return sessionService.getSessionsByFilm(filmId);
                } catch (NumberFormatException e) {
                    return "INVALID_FILM_ID";
                }
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("GET_SCHEDULE")) {

            return scheduleService.getAllSessions();
        }

        if (command.startsWith("ADD_SESSION|")) {
            String[] parts = command.split("\\|");
            if (parts.length >= 5) {
                String film = parts[1];
                String hall = parts[2];
                String startTime = parts[3];
                String price = parts[4];
                System.out.println("film = '" + film + "'");
                System.out.println("hall = '" + hall + "'");
                System.out.println("startTime = '" + startTime + "'");
                System.out.println("price = '" + price + "'");
                return scheduleService.addSession(film, hall, startTime, price);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("BOOKING:")) {
            System.out.println("=== ClientHandler: BOOKING ===");
            System.out.println("Полная команда: " + command);

            String[] parts = command.split(":", 5);  // BOOKING:sessionId:seats:price:userId
            if (parts.length >= 5) {
                try {
                    int sessionId = Integer.parseInt(parts[1]);
                    String seats = parts[2];
                    double totalPrice = Double.parseDouble(parts[3]);
                    int userId = Integer.parseInt(parts[4]);  // ← получаем userId из команды

                    System.out.println("sessionId=" + sessionId + ", userId=" + userId + ", seats=" + seats);

                    return bookingService.createBooking(sessionId, userId, seats, totalPrice);

                } catch (NumberFormatException e) {
                    System.out.println("Ошибка формата: " + e.getMessage());
                    return "INVALID_BOOKING_DATA";
                }
            }
            return "INVALID_COMMAND";
        }


        if (command.equals("GET_HALLS")) {
            return hallService.getAllHalls();
        }

        if (command.equals("GET_HALLS_FULL")) {
            return hallService.getAllHallsFull();
        }

        if (command.startsWith("ADD_HALL:")) {
            String[] parts = command.split(":", 6);
            if (parts.length >= 6) {
                String name = parts[1];
                int rows = Integer.parseInt(parts[2]);
                int seats = Integer.parseInt(parts[3]);
                String type = parts[4];
                boolean blocked = Boolean.parseBoolean(parts[5]);
                return hallService.addHall(name, rows, seats, type, blocked);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("TOGGLE_HALL_BLOCK:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int hallId = Integer.parseInt(parts[1]);
                return hallService.toggleHallBlock(hallId);
            }
            return "INVALID_COMMAND";
        }


        if (command.startsWith("UPDATE_PRICE:")) {
            String[] parts = command.split(":", 5);
            if (parts.length >= 5) {
                return priceService.updatePrice(parts[1], parts[2], parts[3], parts[4]);
            }
            return "INVALID_COMMAND";
        }


        if (command.equals("GET_STATS")) {
            return statsService.getStats();
        }


        if (command.startsWith("REGISTER:")) {
            String[] parts = command.split(":", 5);
            if (parts.length >= 5) {
                return authService.register(parts[1], parts[2], parts[3], parts[4]);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("LOGIN:")) {
            String[] parts = command.split(":", 3);
            if (parts.length >= 3) {
                String username = parts[1];
                String password = parts[2];
                String response = authService.login(username, password);

                if ("LOGIN_OK".equals(response)) {
                    // ← ВОТ ЭТА ЧАСТЬ ВАЖНАЯ
                    currentUserId = authService.getUserId(username);
                    currentUsername = username;
                    System.out.println(" LOGIN OK! username=" + username + ", userId=" + currentUserId);
                }
                return response;
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("GET_MY_BOOKINGS:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int userId = Integer.parseInt(parts[1]);
                return authService.getMyBookings(userId);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("CANCEL_BOOKING:")) {
            String[] parts = command.split(":", 3);
            if (parts.length >= 3) {
                int bookingId = Integer.parseInt(parts[1]);
                int userId = Integer.parseInt(parts[2]);
                return authService.cancelBooking(bookingId, userId);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("GET_USER_PROFILE:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int userId = Integer.parseInt(parts[1]);
                return authService.getUserProfile(userId);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("UPDATE_PROFILE:")) {
            String[] parts = command.split(":", 5);
            if (parts.length >= 5) {
                int userId = Integer.parseInt(parts[1]);
                String email = parts[2];
                String phone = parts[3];
                String newPassword = parts[4];
                return authService.updateProfile(userId, email, phone, newPassword);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("GET_USER_ID:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int userId = authService.getUserId(parts[1]);
                System.out.println("GET_USER_ID: " + parts[1] + " -> " + userId);
                return String.valueOf(userId);
            }
            return "-1";
        }
        if (command.startsWith("DELETE_FILM:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int filmId = Integer.parseInt(parts[1]);
                return filmService.deleteFilm(filmId);
            }
            return "INVALID_COMMAND";
        }

        if (command.startsWith("DELETE_SESSION:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int sessionId = Integer.parseInt(parts[1]);
                return scheduleService.deleteSession(sessionId);
            }
            return "INVALID_COMMAND";
        }

        if (command.equals("GET_ALL_BOOKINGS")) {
            return bookingService.getAllBookings();
        }

        if (command.equals("GET_SCHEDULE_FULL")) {
            return scheduleService.getAllSessionsFull();
        }
        if (command.startsWith("GET_SEATS_MAP:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int sessionId = Integer.parseInt(parts[1]);
                return bookingService.getSeatsMap(sessionId);
            }
            return "INVALID_COMMAND";
        }
        if (command.startsWith("TOGGLE_BLOCK_USER:")) {
            String[] parts = command.split(":", 2);
            if (parts.length >= 2) {
                int userId = Integer.parseInt(parts[1]);
                return authService.toggleBlockUser(userId);
            }
            return "INVALID_COMMAND";
        }

        return "UNKNOWN_COMMAND";
    }
}