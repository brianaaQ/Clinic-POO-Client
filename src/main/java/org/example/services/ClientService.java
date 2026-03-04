package org.example.services;

import org.example.Model.Client;

import java.io.IOException;
import java.util.Map;

public class ClientService {
    private final Client client;
    private static final String DELIMITER = "|";

    //constructor
    public ClientService() {
        this.client = new Client();
    }

    //metoda conectare la server + generarea unei exceptii in caz de cv
    public void connect(String host, int port) throws IOException {
        client.startConnection(host, port);
    }

    public void disconnect() throws IOException {
        client.stopConnection();
    }

    //metoda care trimite o comanda la server iar apoi returneaza un obiect ce contine raspunsul ei
    public ServerResponse sendCommand(String command, Map<String, String> params) throws IOException {
        StringBuilder commandBuilder = new StringBuilder(command);

        if (params != null && !params.isEmpty()) {
            commandBuilder.append(" ");
            boolean first = true;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!first) {
                    commandBuilder.append("&");
                }
                commandBuilder.append(entry.getKey()).append("=").append(entry.getValue());
                first = false;
            }
        }

        String response = client.sendMessage(commandBuilder.toString());
        return parseResponse(response);
    }

    //trimite o comanda fara alti paramentrii si returneaza raspunsul serverului
    public ServerResponse sendCommand(String command) throws IOException {
        return sendCommand(command, null);
    }

    //transforma  raspunsul dintr un string in obiect=> interpreteaza raspunsul
    private ServerResponse parseResponse(String response) {
        String[] parts = response.split("\\" + DELIMITER);
        if (parts.length < 2) {
            return new ServerResponse(false, "Invalid response format", null, null);
        }

        boolean success = "SUCCESS".equals(parts[0]);
        if (!success) {
            return new ServerResponse(false, parts[1], null, null);
        }

        // For successful responses, determine the type and parse accordingly
        if (parts.length >= 3) {
            String dataType = parts[1];
            String[] data = new String[parts.length - 2];
            System.arraycopy(parts, 2, data, 0, data.length);
            return new ServerResponse(true, null, dataType, data);
        }

        return new ServerResponse(true, parts[1], null, null);
    }

    // Inner class to represent server response
    public static class ServerResponse {
        private final boolean success;
        private final String message;
        private final String dataType;
        private final String[] data;

        public ServerResponse(boolean success, String message, String dataType, String[] data) {
            this.success = success;
            this.message = message;
            this.dataType = dataType;
            this.data = data;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getDataType() {
            return dataType;
        }

        public String[] getData() {
            return data;
        }

        public String getDataField(int index) {
            return data != null && index < data.length ? data[index] : null;
        }

        public int getDataCount() {
            return data != null ? data.length : 0;
        }
    }
}
