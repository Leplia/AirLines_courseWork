package com.courcach.Server.Services.Client;

import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Ticket;
import com.courcach.Server.Services.ClassesForRequests.Users;

import java.io.Serializable;
import java.time.LocalDate;

public class ClientRequest implements Serializable {
    private final String request;
    private Float sum;
    private Users user;
    private int orderNumber;
    private double wallet;
    private Flight flight;
    private int seats;
    private Ticket ticket;

    public ClientRequest(String request) {
        this.request = request;
    }

    public ClientRequest(String request,Users user,Float sum) {
        this.request = request;
        this.user = user;
        this.sum = sum;
    }

    public ClientRequest(String request,int orderNumber,Users user) {
        this.request = request;
        this.orderNumber = orderNumber;
        this.user = user;
    }



    public ClientRequest(String request,Users user) {
        this.request = request;
        this.user = user;
    }

    public ClientRequest(String request, Flight flight) {
        this.request = request;
        this.flight = flight;
    }


    public ClientRequest(String request,Users user,Double wallet) {
        this.request = request;
        this.user = user;
        this.wallet = wallet;
    }

    public ClientRequest(String request, Flight selectedFlight, Integer seats, Users user) {
        this.request = request;
        this.flight = selectedFlight;
        this.seats = seats;
        this.user = user;
    }

    public ClientRequest(String request, Ticket ticket, Integer seats) {
        this.request = request;
        this.ticket = ticket;
        this.seats = seats;
    }

    public ClientRequest(String request, Ticket ticket) {
        this.request = request;
        this.ticket = ticket;
    }

    public String getRequest() {return request;}
    public Float getSum() {return sum;}
    public Users getUser() {return user;}
    public int getOrderNumber() {return orderNumber;}
    public double getWallet() {return wallet;}
    public Flight getFlight() {return flight;}
    public Ticket getTicket() {return ticket;}
    public Integer getSeats() {return seats;}
}
