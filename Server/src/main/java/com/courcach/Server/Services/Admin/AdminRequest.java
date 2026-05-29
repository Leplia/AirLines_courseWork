package com.courcach.Server.Services.Admin;

import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Users;

import java.io.Serializable;
import java.time.LocalDate;

public class AdminRequest implements Serializable {
    private final String request;
    private Users user;
    private LocalDate firstDate;
    private LocalDate lastDate;
    private Flight flight;
    private String notification;

    public AdminRequest(String request) {
        this.request = request;
    }

    public AdminRequest(String request, Users user) {
        this.request = request;
        this.user = user;
    }

    public AdminRequest(String request, Flight flight){
        this.request = request;
        this.flight = flight;
    }

    public AdminRequest(String request, String notification){
        this.request = request;
        this.notification = notification;
    }

    public AdminRequest(String request, LocalDate firstDate, LocalDate lastDate){
        this.request = request;
        this.firstDate = firstDate;
        this.lastDate = lastDate;
    }




    public String getRequest() {return request;}
    public Users getUser() {return user;}
    public Flight getFlight() {return flight;}
    public LocalDate getFirstDate() {return firstDate;}
    public LocalDate getLastDate() {return lastDate;}
    public String getNotification() {return notification;}
}
