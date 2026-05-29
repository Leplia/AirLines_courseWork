package com.courcach.Server.Handlers;

import com.courcach.Server.Services.Admin.Responce.FlightResponse;
import com.courcach.Server.Services.Admin.Responce.NotificationResponse;
import com.courcach.Server.Services.Admin.Responce.TicketsResponse;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Ticket;
import com.courcach.Server.Services.Client.ClientRequest;
import com.courcach.Server.Services.Client.ClientResponse.ClientOrderResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientHandler extends RoleHandler {
    public ClientHandler(Socket userSocket, ObjectInputStream in, ObjectOutputStream out) {
        super(userSocket, in, out);
    }

    @Override
    public void handle() throws IOException, ClassNotFoundException {
        while (!exit) {
            ClientRequest request = (ClientRequest) in.readObject();
            if(request instanceof ClientRequest) {
                ClientOrderResponse orderResponse = new ClientOrderResponse();
                NotificationResponse notificationResponse = new NotificationResponse();
                TicketsResponse ticketsResponse = new TicketsResponse();
                FlightResponse flightResponse = new FlightResponse();
                switch (request.getRequest()){

                    //Tickets
                    case "getUserTickets"->{
                        List<Ticket> tickets = ticketsResponse.getUserTickets(request.getUser().getLogin());
                        out.writeObject(tickets);
                        out.flush();
                    }

                    case "bookTicket"->{
                        ticketsResponse.bookTicket(request.getFlight(), request.getSeats(),request.getUser().getLogin());
                    }

                    case "cancelTicket"->{
                        ticketsResponse.cancelTicket(request.getTicket());
                    }

                    //Notification
                    case "sendUserNotification"->{
                        String notification = notificationResponse.getNotification();
                        out.writeObject(notification);
                        out.flush();
                    }

                    //Flights
                    case "flightSearchData"->{
                        List<Flight> flights = flightResponse.getFlightData();
                        out.writeObject(flights);
                        out.flush();
                    }

                    case "getSelectedFlights"->{
                        List<Flight> flights = flightResponse.getSelectedFlights(request.getFlight());
                        out.writeObject(flights);
                        out.flush();
                    }

                    case "getAllFlights"->{
                        List<Flight> flights = flightResponse.getAllFlights();
                        out.writeObject(flights);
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
