package com.courcach.Server.Services.ClassesForRequests;

import java.text.DecimalFormat;

public class Baggage {
    private final String baggage_id;
    private final String ticket_id;
    private final DecimalFormat weight;
    private final String type;
    private final String status;

    public Baggage(String baggageId, String ticketId, DecimalFormat weight, String type, String status) {
        this.baggage_id = baggageId;
        this.ticket_id = ticketId;
        this.weight = weight;
        this.type = type;
        this.status = status;
    }

    //Геттеры
    public String getBaggage_id() { return baggage_id; }
    public String getTicket_id() { return ticket_id; }
    public DecimalFormat getWeight() { return weight; }
    public String getType() { return type; }
    public String getStatus() { return status; }

}
