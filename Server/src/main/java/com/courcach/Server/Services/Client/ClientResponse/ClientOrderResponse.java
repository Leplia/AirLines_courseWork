package com.courcach.Server.Services.Client.ClientResponse;

import com.courcach.Database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientOrderResponse {
    private String message;

    public ClientOrderResponse(){}

    public ClientOrderResponse(String message) {
        this.message = message;
    }

    public String getMessage() {return message;}



}
