package com.courcach.Server.Services.ClassesForRequests;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Flight implements Serializable {
    private String flight_id;
    private String flight_number;
    private String airline_id;
    private LocalDate departure_date;
    private LocalDate arrival_date;
    private LocalTime departure_time;
    private LocalTime arrival_time;
    private String from_where;
    private String to_where;
    private String flight_status;
    private int seats_number;
    private  Airline airline;

    public static List<String> flightStatus=new ArrayList<>(List.of("По расписанию","Задержан", "Отменен", "В пути", "Прибыл"));

    public Flight() {}

    public Flight(String flightId, String flightNumber, String airlineId, LocalDate departureDate, LocalDate arrivalDate, LocalTime departureTime, LocalTime arrivalTime, String fromWhere, String toWhere, String flightStatus){

        this.flight_id = flightId;
        this.flight_number = flightNumber;
        this.airline_id = airlineId;
        this.departure_date = departureDate;
        this.arrival_date=arrivalDate;
        this.departure_time = departureTime;
        this.arrival_time = arrivalTime;
        this.from_where = fromWhere;
        this.to_where = toWhere;
        this.flight_status = flightStatus;
    }

    public Flight(String flight_number,LocalDate departure_date, LocalDate arrival_date, LocalTime departure_time, LocalTime arrival_time, String fromWhere, String toWhere, String flight_status, Airline airline){
        this.flight_id = flight_number;
        this.flight_number = flight_number;
        this.departure_date = departure_date;
        this.arrival_date=arrival_date;
        this.departure_time = departure_time;
        this.arrival_time = arrival_time;
        this.from_where = fromWhere;
        this.to_where = toWhere;
        this.flight_status = flight_status;
        this.airline=airline;
    }
    public Flight(String flight_id,String flight_number,LocalDate departure_date, LocalDate arrival_date, LocalTime departure_time, LocalTime arrival_time, String fromWhere, String toWhere, String flight_status, Airline airline){
        this.flight_id=flight_id;
        this.flight_number = flight_number;
        this.departure_date = departure_date;
        this.arrival_date=arrival_date;
        this.departure_time = departure_time;
        this.arrival_time = arrival_time;
        this.from_where = fromWhere;
        this.to_where = toWhere;
        this.flight_status = flight_status;
        this.airline=airline;
    }
    public Flight(String flight_id, String from_where, String to_where, LocalDate departure_date, LocalTime departure_time){
        this.flight_id=flight_id;
        this.from_where = from_where;
        this.to_where = to_where;
        this.departure_date = departure_date;
        this.departure_time = departure_time;
    }
    //Геттеры
    public String getFlight_id() { return flight_id; }
    public String getFlight_number() { return flight_number; }
    public String getAirline_id() { return airline_id; }
    public LocalDate getDeparture_date() { return departure_date; }
    public LocalTime getDeparture_time() { return departure_time; }
    public LocalTime getArrival_time() { return arrival_time; }
    public LocalDate getArrival_date() { return arrival_date; }
    public String getFlight_status() { return flight_status; }
    public Airline getAirline() { return airline; }
    public String getFrom_where() { return from_where;}
    public String getTo_where() { return to_where;}
    public Integer getSeats_number() { return seats_number; }
    public List<String> getFlightStatus() { return flightStatus;}
    //Сеттеры
    public void setFlight_id(String flight_id) { this.flight_id = flight_id; }
    public void setDeparture_date(LocalDate departure_date) { this.departure_date = departure_date; }
    public void setDeparture_time(LocalTime departure_time) { this.departure_time = departure_time; }
    public void setFrom_where(String from_where) { this.from_where = from_where; }
    public void setTo_where(String to_where) { this.to_where = to_where; }
    public void setFlight_status(String status){this.flight_status = status;}
    public void setAirline(Airline airline){this.airline = airline;}
    public void setFlight_number(String flight_number){this.flight_number = flight_number;}
    public void setArrival_time(LocalTime arrival_time){this.arrival_time = arrival_time;}
    public void setArrival_date(LocalDate arrival_date){this.arrival_date = arrival_date;}
    public void setSeats_number(int seats_number){this.seats_number = seats_number;}

}
