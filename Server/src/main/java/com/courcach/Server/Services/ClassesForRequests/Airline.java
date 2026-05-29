package com.courcach.Server.Services.ClassesForRequests;

import java.io.Serializable;

public class Airline implements Serializable {
    private final String airline_id;
    private String name;
    private String code;
    private String country;
    private float flight_price;

    public Airline(String airline_id, String name, float flight_price) {
        this.airline_id = airline_id;
        this.name = name;
        this.flight_price = flight_price;

    }

    public Airline(String airlineId, String name, String code, String country) {
        this.airline_id = airlineId;
        this.name = name;
        this.code = code;
        this.country = country;
    }

    public Airline(String airlineId, String name) {
        this.airline_id = airlineId;
        this.name = name;
        this.code = null;
        this.country = null;
    }

    //Геттеры
    public String getAirline_id() { return airline_id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getCountry() { return country; }
    public float getFlightPrice() { return flight_price; }

    //Сеттеры
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }
    public void setCountry(String country) { this.country = country; }
    public float getFlight_price() { return flight_price; }
}
