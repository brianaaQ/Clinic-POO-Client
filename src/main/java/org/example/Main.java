package org.example;

import org.example.services.ClientService;
import org.example.services.ClinicClientApp;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        //conectarea la server
        try {
            ClientService clientService = new ClientService();
            clientService.connect("127.0.0.1", 5555);
            System.out.println("Connected to Medical Clinic Server.");

            ClinicClientApp app = new ClinicClientApp(clientService);
            app.run();

            clientService.disconnect();
            System.out.println("Disconnected from server.");
        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}