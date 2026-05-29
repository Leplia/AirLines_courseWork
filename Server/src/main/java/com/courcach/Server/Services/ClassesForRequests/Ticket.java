package com.courcach.Server.Services.ClassesForRequests;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.time.LocalDate;

public class Ticket implements Serializable {
    private String ticket_id;
    private String client_login;
    private String flight_id;
    private LocalDate purchase_date;
    private DecimalFormat price;
    private int seat;
    private Users user;
    private Flight flight;

    public Ticket(String ticket_id, String client_login, String flight_id, LocalDate purchase_date, DecimalFormat price, int seat) {
        this.ticket_id = ticket_id;
        this.client_login = client_login;
        this.flight_id = flight_id;
        this.purchase_date = purchase_date;
        this.price = price;
        this.seat = seat;
    }

    public Ticket(String ticket_id, Users user, Flight flight, int seat) {
        this.ticket_id = ticket_id;
        this.user = user;
        this.flight = flight;
        this.seat = seat;
    }
    public Ticket(){
        this.ticket_id = "";
        this.client_login = "";
        this.flight_id = "";
        this.purchase_date = LocalDate.now();
        this.price = new DecimalFormat("0.00");
        this.seat = 0;
        this.user = new Users();
        this.flight = new Flight();
    }

    // Геттеры
    public String getTicketId() { return ticket_id; }
    public String getClientLogin() { return client_login;}
    public String getFlightId() { return flight_id; }
    public LocalDate getPurchaseDate() { return purchase_date; }
    public DecimalFormat getPrice() { return price; }
    public int getSeat() { return seat; }
    public String getUserLastName() {return user.getLastName();}
    public String getUserFirstName() {return user.getFirstName();}
    public Users getUser() { return user; }
    public Flight getFlight() {return this.flight;}
    //Сеттеры
    public void setTicketId(String ticket_id) { this.ticket_id = ticket_id; }
    public void setClientLogin(String client_login) { this.client_login = client_login; }
    public void setFlightId(String flight_id) { this.flight_id = flight_id; }
    public void setPurchaseDate(LocalDate purchase_date) { this.purchase_date = purchase_date; }
    public void setPrice(DecimalFormat price) { this.price = price; }
    public void setSeat(int seat) { this.seat = seat; }
    public void setUsername(Users user) { this.user = user; }
    public void setFlight(Flight flight) { this.flight = flight; }
    public void setUserFirstName(String firstName) { this.user.setFirstName(firstName); }
    public void setUserLastName(String lastName) { this.user.setLastName(lastName); }


}