package JavaClient;


import java.net.Socket;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {

        // IP address and port of our server.
        String address = "127.0.0.1";
        int port = 5000;

        // Establish a TCP connection to the server.
        Socket socket = new Socket(address, port);

        System.out.println("Connected to server!");

        // Read input from the user's keyboard.
        Scanner scnr = new Scanner(System.in);

        // OUTGOING INFORMATION:
        // Used to send messages to the server.
        PrintWriter output = new PrintWriter(
            socket.getOutputStream(), true
        );

        // INCOMING INFORMATION:
        // Used to receive messages from the server.
        BufferedReader input = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        // Create a separate thread to listen for
        // incoming messages from the server.
        Thread receiver = new Thread(() -> {

            try {

                String message;

                // Wait for incoming messages from the server.
                while ((message = input.readLine()) != null) {

                    // Display the incoming message.
                    System.out.println(message);
                }

            } catch (IOException e) {

                if (!socket.isClosed()) {
                    System.out.println("Connection lost.");
                }
            }
        });

        // Start the receiving thread.
        receiver.start();

        // Main client loop for sending messages.
        while (scnr.hasNextLine()) {

            // Wait for the user to press Enter.
            String message = scnr.nextLine();

            // Exit the client if the user types quit.
            if (message.equals("quit")) {
                break;
            }

            // SEND INFORMATION TO THE SERVER HERE.
            output.println(message);
        }

        // Disconnect from the server.
        socket.close();

        scnr.close();

        System.out.println("Disconnected from server.");
    }
}
