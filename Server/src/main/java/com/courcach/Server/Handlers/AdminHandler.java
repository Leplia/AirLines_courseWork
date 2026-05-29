package com.courcach.Server.Handlers;

import com.courcach.Server.Services.Admin.AdminRequest;
import com.courcach.Server.Services.Admin.Responce.AllUsersResponce;
import com.courcach.Server.Services.Admin.Responce.FlightResponse;
import com.courcach.Server.Services.Admin.Responce.NotificationResponse;
import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Users;

import java.io.Console;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class AdminHandler extends RoleHandler {
    public AdminHandler(Socket userSocket, ObjectInputStream in, ObjectOutputStream out) {
        super(userSocket, in, out);
    }

    @Override
    public void handle() throws IOException, ClassNotFoundException {
        while (!exit) {
            AdminRequest request = (AdminRequest) in.readObject();
            if(request instanceof AdminRequest) {
                AllUsersResponce service = new AllUsersResponce();
                FlightResponse flightResponse = new FlightResponse();
                NotificationResponse notificationResponse = new NotificationResponse();
                switch (request.getRequest()) {
                    // USERS
                    case "takeAllUsers"->{
                        List<Users> users = service.takeAllUsers();
                        out.writeObject(users);
                        out.flush();
                    }
                    case "blockUser"->{
                        service.blockUser(request.getUser().getLogin());
                    }
                    case "unlockUser"->{
                        service.unlockUser(request.getUser().getLogin());
                    }
                    case "delUser"->{
                        service.delUser(request.getUser().getLogin());
                    }
                    case "giveAdminStatus"->{
                        service.giveAdminStatus(request.getUser().getLogin());
                    }


                    // WORK WITH FLIGHTS
                    case "companyRequest"->{
                        List<Airline> companies = flightResponse.getAllAirlines();
                        out.writeObject(companies);
                        out.flush();
                    }

                    case "sendAllFlights"->{
                        List<Flight> flights = flightResponse.getAllFlights();
                        out.writeObject(flights);
                        out.flush();
                    }

                    case "addNewFlight"->{
                        flightResponse.addNewFlight(request.getFlight());
                    }

                    case "cancelFlight"->{
                        flightResponse.cancelFlight(request.getFlight());
                    }

                    case "changeFlight"->{
                        flightResponse.changeFlight(request.getFlight());
                        System.out.println("Изменение рейса");
                    }

                    //Notification

                    case "saveNotification"->{
                        notificationResponse.saveNotification(request.getNotification());
                    }

                    case "sendNotification"->{
                        String notification = notificationResponse.getNotification();
                        out.writeObject(notification);
                        out.flush();
                    }

                    case "exit"->{
                        exit = true;
                    }
                }
            }
        }
    }
}
