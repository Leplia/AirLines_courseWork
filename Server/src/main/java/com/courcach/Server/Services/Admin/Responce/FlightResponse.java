package com.courcach.Server.Services.Admin.Responce;

import com.courcach.Database.DatabaseConnection;
import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FlightResponse {
    public List<Airline> getAllAirlines() {
        List<Airline> airlines = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name, airline_id FROM airlines")) {

            while (rs.next()) {
                airlines.add(new Airline(rs.getString("airline_id"),rs.getString("name")));
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка авиакомпаний: " + e.getMessage());
        }

        return airlines;
    }

    public List<Flight> getAllFlights() {
        String sql = "SELECT " +
                "f.flight_id, " +
                "f.airline_id, " +
                "a.name AS airline_name, " +
                "a.flight_price AS flight_price, " +
                "f.flight_number, " +
                "f.departure_date, " +
                "f.departure_time, " +
                "f.arrival_time, " +
                "f.arrival_date, " +
                "f.flight_status, " +
                "f.from_where, " +
                "f.to_where, " +
                "f.seats_number " +
                "FROM flights f " +
                "JOIN airlines a ON f.airline_id = a.airline_id";

        List<Flight> flights = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Airline airline = new Airline(
                        rs.getString("airline_id"),
                        rs.getString("airline_name"),
                        rs.getFloat("flight_price")
                );

                Flight flight = new Flight(
                        rs.getString("flight_id"),
                        rs.getString("flight_number"),
                        rs.getDate("departure_date").toLocalDate(),
                        rs.getDate("arrival_date").toLocalDate(),
                        rs.getTime("departure_time").toLocalTime(),
                        rs.getTime("arrival_time").toLocalTime(),
                        rs.getString("from_where"),
                        rs.getString("to_where"),
                        rs.getString("flight_status"),
                        airline
                );
                flight.setSeats_number(rs.getInt("seats_number"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка рейсов: " + e.getMessage());
        }

        return flights;
    }

    public void addNewFlight(Flight flight) {
        String getMaxIdSQL = "SELECT MAX(CAST(SUBSTRING(flight_id, 2) AS UNSIGNED)) AS max_id FROM flights";
        String insertSQL = "INSERT INTO flights (" +
                "flight_id, airline_id, flight_number, " +
                "departure_date, departure_time, " +
                "arrival_time, arrival_date, flight_status, " +
                "from_where, to_where, seats_number) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement getIdStmt = conn.prepareStatement(getMaxIdSQL);
             ResultSet rs = getIdStmt.executeQuery()) {

            int newIdNum = 1;
            if (rs.next()) {
                newIdNum = rs.getInt("max_id") + 1;
            }
            String newFlightId = String.format("F%05d", newIdNum);
            flight.setFlight_id(newFlightId);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, flight.getFlight_id());
                insertStmt.setString(2, flight.getAirline().getAirline_id());
                insertStmt.setString(3, flight.getFlight_number());
                insertStmt.setDate(4, Date.valueOf(flight.getDeparture_date()));
                insertStmt.setTime(5, Time.valueOf(flight.getDeparture_time()));
                insertStmt.setTime(6, Time.valueOf(flight.getArrival_time()));
                insertStmt.setDate(7, Date.valueOf(flight.getArrival_date()));
                insertStmt.setString(8, flight.getFlight_status());
                insertStmt.setString(9, flight.getFrom_where());
                insertStmt.setString(10, flight.getTo_where());
                insertStmt.setInt(11, flight.getSeats_number());

                insertStmt.executeUpdate();
                System.out.println("Добавлен рейс: " + flight.getFlight_id());
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при добавлении рейса: " + e.getMessage());
        }
    }


    public void cancelFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }

        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = DatabaseConnection.getConnection();
            String sql = "UPDATE flights SET flight_status = 'Отменён' WHERE flight_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1, flight.getFlight_id());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Failed to cancel flight, no rows affected");
            }

            System.out.println("Flight " + flight.getFlight_id() + " has been cancelled successfully");

        } catch (SQLException e) {
            System.err.println("Error cancelling flight: " + e.getMessage());
            throw new RuntimeException("Failed to cancel flight", e);
        } finally {
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    public List<Flight> getSelectedFlights(Flight flight) {
        List<Flight> flights = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT " +
                "f.flight_id, " +
                "f.airline_id, " +
                "a.name AS airline_name, " +
                "a.flight_price AS flight_price, " +
                "f.flight_number, " +
                "f.departure_date, " +
                "f.departure_time, " +
                "f.arrival_time, " +
                "f.arrival_date, " +
                "f.flight_status, " +
                "f.from_where, " +
                "f.to_where, " +
                "f.seats_number " +
                "FROM flights f " +
                "JOIN airlines a ON f.airline_id = a.airline_id " +
                "WHERE f.from_where = ? AND f.to_where = ? ");

        if (flight.getDeparture_date() != null) {
            sql.append(" AND f.departure_date = ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            stmt.setString(1, flight.getFrom_where());
            stmt.setString(2, flight.getTo_where());
            if (flight.getDeparture_date() != null) {
                stmt.setDate(3, java.sql.Date.valueOf(flight.getDeparture_date()));
            }


            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Airline airline = new Airline(rs.getString("airline_id"), rs.getString("airline_name"), rs.getFloat("flight_price"));

                    Flight foundFlight = new Flight();
                    foundFlight.setFlight_id(rs.getString("flight_id"));
                    foundFlight.setFlight_number(rs.getString("flight_number"));
                    foundFlight.setDeparture_date(rs.getDate("departure_date").toLocalDate());
                    foundFlight.setDeparture_time(rs.getTime("departure_time").toLocalTime());
                    foundFlight.setArrival_time(rs.getTime("arrival_time").toLocalTime());
                    foundFlight.setArrival_date(rs.getDate("arrival_date").toLocalDate());
                    foundFlight.setFlight_status(rs.getString("flight_status"));
                    foundFlight.setFrom_where(rs.getString("from_where"));
                    foundFlight.setTo_where(rs.getString("to_where"));
                    foundFlight.setAirline(airline);
                    foundFlight.setSeats_number(rs.getInt("seats_number"));

                    flights.add(foundFlight);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public List<Flight> getFlightData() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT departure_date, from_where, to_where FROM flights";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Flight flight = new Flight();
                flight.setDeparture_date(rs.getDate("departure_date").toLocalDate());
                flight.setFrom_where(rs.getString("from_where"));
                flight.setTo_where(rs.getString("to_where"));

                flights.add(flight);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return flights;
    }

    public void changeFlight(Flight flight) {
        String sql = "UPDATE flights SET " +
                "airline_id = ?, " +
                "flight_number = ?, " +
                "departure_date = ?, " +
                "departure_time = ?, " +
                "arrival_date = ?, " +
                "arrival_time = ?, " +
                "flight_status = ?, " +
                "from_where = ?, " +
                "to_where = ?, " +
                "seats_number = ? " +
                "WHERE flight_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getAirline().getAirline_id());
            stmt.setString(2, flight.getFlight_number());
            stmt.setDate(3, java.sql.Date.valueOf(flight.getDeparture_date()));
            stmt.setTime(4, java.sql.Time.valueOf(flight.getDeparture_time()));
            stmt.setDate(5, java.sql.Date.valueOf(flight.getArrival_date()));
            stmt.setTime(6, java.sql.Time.valueOf(flight.getArrival_time()));
            stmt.setString(7, flight.getFlight_status());
            stmt.setString(8, flight.getFrom_where());
            stmt.setString(9, flight.getTo_where());
            stmt.setInt(10, flight.getSeats_number());
            stmt.setString(11, flight.getFlight_id());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
