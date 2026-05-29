package com.courcach.Server.Services.Admin.Responce;

import com.courcach.Database.DatabaseConnection;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Ticket;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TicketsResponse {
    public List<Ticket> getUserTickets(String userLogin) {
        List<Ticket> tickets = new ArrayList<>();
        String query = "SELECT t.ticket_id, " +
                "u.firstName, u.lastName, " +
                "f.flight_id, " +
                "f.from_where, f.to_where, " +
                "f.departure_date, f.departure_time, " +
                "t.seat " +
                "FROM tickets t " +
                "JOIN users u ON t.client_login = u.login " +
                "JOIN flights f ON t.flight_id = f.flight_id " +
                "WHERE t.client_login = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, userLogin);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ticket ticket = new Ticket();
                    ticket.setTicketId(rs.getString("ticket_id"));
                    ticket.setUserFirstName(rs.getString("firstName"));
                    ticket.setUserLastName(rs.getString("lastName"));
                    ticket.setFlight(new Flight(
                            rs.getString("flight_id"),
                            rs.getString("from_where"),
                            rs.getString("to_where"),
                            rs.getDate("departure_date").toLocalDate(),
                            rs.getTime("departure_time").toLocalTime()
                    ));
                    ticket.setSeat(rs.getInt("seat"));

                    tickets.add(ticket);
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении билетов: " + e.getMessage());
            e.printStackTrace();
        }

        return tickets;
    }

    public void bookTicket(Flight flight, int seats, String userLogin) {
        if (flight == null || seats <= 0 || userLogin == null || userLogin.isEmpty()) {
            throw new IllegalArgumentException("Некорректные параметры бронирования");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Получаем максимальный ticket_id
                String maxIdQuery = "SELECT MAX(CAST(SUBSTRING(ticket_id, 5) AS UNSIGNED)) FROM tickets";
                int maxId = 0;

                try (PreparedStatement maxIdStmt = conn.prepareStatement(maxIdQuery);
                     ResultSet rs = maxIdStmt.executeQuery()) {
                    if (rs.next()) {
                        maxId = rs.getInt(1);
                    }
                }

                String ticketId = "TKT-" + (maxId + 1);
                LocalDate purchaseDate = LocalDate.now();
                BigDecimal price = BigDecimal.valueOf(flight.getAirline().getFlight_price()).multiply(BigDecimal.valueOf(seats));

                // Обновляем количество мест
                String updateFlightSQL = "UPDATE flights SET seats_number = seats_number - ? WHERE flight_id = ? AND seats_number >= ?";
                try (PreparedStatement flightStmt = conn.prepareStatement(updateFlightSQL)) {
                    flightStmt.setInt(1, seats);
                    flightStmt.setString(2, flight.getFlight_id());
                    flightStmt.setInt(3, seats);

                    if (flightStmt.executeUpdate() == 0) {
                        throw new SQLException("Недостаточно свободных мест");
                    }
                }

                // Создаем билет
                String insertTicketSQL = "INSERT INTO tickets (ticket_id, client_login, flight_id, purchase_date, price, seat) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ticketStmt = conn.prepareStatement(insertTicketSQL)) {
                    ticketStmt.setString(1, ticketId);
                    ticketStmt.setString(2, userLogin);
                    ticketStmt.setString(3, flight.getFlight_id());
                    ticketStmt.setDate(4, Date.valueOf(purchaseDate));
                    ticketStmt.setBigDecimal(5, price);
                    ticketStmt.setInt(6, seats);
                    ticketStmt.executeUpdate();
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Ошибка при бронировании билета: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подключения к базе данных: " + e.getMessage(), e);
        }
    }

    public void cancelTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Билет не может быть null");
        }

        System.out.println("[DEBUG] Отмена билета: " + ticket.getTicketId());
        System.out.println("[DEBUG] Возвращаем мест: " + ticket.getSeat() + ", рейс: " + ticket.getFlight().getFlight_id());

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Отключаем авто-коммит

            try {
                // 1. Удаляем билет
                String deleteTicketSQL = "DELETE FROM tickets WHERE ticket_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteTicketSQL)) {
                    deleteStmt.setString(1, ticket.getTicketId());
                    int rowsDeleted = deleteStmt.executeUpdate();

                    if (rowsDeleted == 0) {
                        throw new SQLException("Билет не найден (ticket_id: " + ticket.getTicketId() + ")");
                    }
                    System.out.println("[DEBUG] Билет удалён, строк затронуто: " + rowsDeleted);
                }

                // 2. Возвращаем места в рейс
                String updateFlightSQL = "UPDATE flights SET seats_number = seats_number + ? WHERE flight_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateFlightSQL)) {
                    updateStmt.setInt(1, ticket.getSeat());
                    updateStmt.setString(2,(String) ticket.getFlight().getFlight_id());

                    int rowsUpdated = updateStmt.executeUpdate();
                    if (rowsUpdated == 0) {
                        throw new SQLException("Рейс не найден (flight_id: " + ticket.getFlightId() + ")");
                    }
                    System.out.println("[DEBUG] Места возвращены, строк затронуто: " + rowsUpdated);
                }

                conn.commit(); // Фиксируем изменения
                System.out.println("[SUCCESS] Билет отменён, места возвращены");

            } catch (SQLException e) {
                conn.rollback(); // Откатываем при ошибке
                System.err.println("[ERROR] Откат транзакции: " + e.getMessage());
                throw new RuntimeException("Ошибка при отмене билета: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подключения к БД: " + e.getMessage(), e);
        }
    }
}
