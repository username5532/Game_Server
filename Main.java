
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.*;
import java.util.Iterator;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets; 

import java.security.SecureRandom;
import org.bouncycastle.crypto.generators.OpenBSDBCrypt; 

public class Main {

    public static void main(String[] args) throws IOException {

        // Initialize the server.
        Selector selector = Selector.open();

        ServerSocketChannel server = ServerSocketChannel.open();

        server.bind(new InetSocketAddress("127.0.0.1", 5000));
        server.configureBlocking(false);
        server.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("Server listening on port 5000");

        // Main server event loop.
        while (true) {

            selector.select();

            Iterator<SelectionKey> iterator =
                selector.selectedKeys().iterator();

            while (iterator.hasNext()) {

                SelectionKey key = iterator.next();
                iterator.remove();

                if (!key.isValid()) {
                    continue;
                }

                try {

                    // Dispatch the event to the appropriate method.
                    if (key.isAcceptable()) {

                        acceptClient(server, selector);

                    } else if (key.isReadable()) {

                        readClient(key);

                    } else if (key.isWritable()) {

                        writeClient(key);
                    }

                } catch (IOException e) {

                    if (key.channel() == server) {
                        throw e;
                    }

                    key.channel().close();
                }
            }
        }
    }



    public static void sendMessage(SocketChannel client, String message) throws IOException {
        // when calling this function remember its sendMessage(client, "your message");
        ByteBuffer output = ByteBuffer.wrap((message + "\r\n").getBytes(StandardCharsets.UTF_8));
        client.write(output);
    }

    public static void handleInput(SocketChannel client, Client state, String input) throws IOException { 
        sendMessage(client, "Inside handle input function");
        System.out.println("Received From Client: " + input);
        if (input.equals("stats")) {
            // name roomid money items
            sendMessage(client, "Name: " + state.player.name);
            sendMessage(client, "RoomID: " + state.player.roomID);
            sendMessage(client, "Money: " + state.player.money);
            sendMessage(client, "items: " + state.player.items);
            System.out.println("printing players items");
            System.out.println(state.player.items.get(0));
            System.out.println("Size of players items" + state.player.items.size());
            for (int i = 0; i < state.player.items.size(); i++) {
                System.out.println("["+i+"]: " + state.player.items.get(i));
            }
        }
        if (input.equals("plant seed")) {
            sendMessage(client, "you want to plant seed");
            if (state.player.items.contains("seed") && state.player.items.contains("soil") && state.player.items.contains("water")) {
                System.out.println("Player has all items to plant seed");
                state.player.items.remove("seed");
                sendMessage(client, "Seed has been removed");
                state.player.items.remove("soil");
                sendMessage(client, "Soil has been removed");
                state.player.items.remove("water");
                sendMessage(client, "Water has been removed");
                state.player.items.add("plant");
                sendMessage(client, "Plant has been added");
            }
            else {
                sendMessage(client, "You need seed soil water");
            }
            //state.player.items.remove("seed");
            //sendMessage(client, "seed removed");
            //sendMessage(client, "Items: " + state.player.items);
            //state.player.items.add("plant");
            //sendMessage(client, "plant added");
            //sendMessage(client, "Items: " + state.player.items);
        
            PlayerManager.savePlayer(state.player);
        }

        if (input.equals("purchase seed")) {
            System.out.println("player wants to purchase seed");
            state.player.items.add("seed");
            sendMessage(client, "you have purchased seed");
            sendMessage(client, "Money: " + state.player.money);
            state.player.money -= 20.0;
            sendMessage(client, "-20, Money: " + state.player.money);

            PlayerManager.savePlayer(state.player);
            System.out.println("Player saved");
        }
        if (input.equals("refill water")) {
            System.out.println("player wants to refill water");
            state.player.items.add("water");
            sendMessage(client, "you have refilled water");
        }

        if (input.equals("purchase soil")) {
            System.out.println("player wants to purchase soil");
            state.player.items.add("soil");
            sendMessage(client, "you have purchased soil");
            sendMessage(client, "Money: " + state.player.money);
            state.player.money -= 20.0;
            sendMessage(client, "-20, Money: " + state.player.money);

            PlayerManager.savePlayer(state.player);
            System.out.println("Player saved");
        }
        
        


    }

    public static void clientLogin(SocketChannel client, Client state, String input) throws IOException {

            //MENU, LOGIN_USERNAME, LOGIN_PASSWORD, REGISTER_USERNAME, REGISTER_PASSWORD, AUTHENTICATED
            switch (state.state) {
                case MENU -> {
                    switch(input.trim()) {
                        case "1" -> {
                            state.state = ClientState.LOGIN_USERNAME;
                            sendMessage(client, "Login Username: ");
                        }
                        case "2" -> {
                            state.state = ClientState.REGISTER_USERNAME;
                            sendMessage(client, "Choose username: ");
                        }
                        default -> sendMessage(client, "1: Login, 2: Sign up");
                    }
                }
                
                case LOGIN_USERNAME, REGISTER_USERNAME -> {
                    String username = input.trim(); 
                    boolean signingUp = state.state == ClientState.REGISTER_USERNAME;
                    if (!username.matches("[a-zA-Z0-9_]{1,24}")) {
                        sendMessage(client, "Use 1-24 letters, numbers, or underscores. Try again: ");
                    } else if (signingUp && PlayerManager.playerExists(username)) {
                        sendMessage(client, "That username is taken. Please choose another: ");
                    } else if (!signingUp && !PlayerManager.playerExists(username)) {
                        sendMessage(client, "Player not found. Please try another username: ");
                    } else {
                        state.username = username;
                        state.state = signingUp ? ClientState.REGISTER_PASSWORD : ClientState.LOGIN_PASSWORD;
                        sendMessage(client, signingUp ? "Choose a Password: " : "Enter your password: ");
                    }
                }

                case REGISTER_PASSWORD -> {
                    byte[] password = input.getBytes(StandardCharsets.UTF_8);
                    if (password.length == 0 || password.length > 72) {
                        sendMessage(client, "Choose a password between 1 and 72 UTF-8 bytes.");
                        return;
                    }
                    byte[] salt = new byte[16];
                    new SecureRandom().nextBytes(salt);
                    Player player = new Player(state.username);
                    player.passwordHash = OpenBSDBCrypt.generate(password, salt, 12);
                    PlayerManager.savePlayer(player);
                    Player saved = PlayerManager.loadPlayer(state.username);
                    System.out.println("Saved hash matches signup input: " + OpenBSDBCrypt.checkPassword(saved.passwordHash, password));
                    state.state = ClientState.MENU;
                    sendMessage(client, "Account Created! Enter 1 to login, or 2 to sign up.");
                }

                case LOGIN_PASSWORD -> {
                    byte[] password = input.getBytes(StandardCharsets.UTF_8);
                    Player player = PlayerManager.loadPlayer(state.username);
                    if (player != null && player.passwordHash != null && password.length > 0 && password.length <= 72 && OpenBSDBCrypt.checkPassword(player.passwordHash, password)) {
                        state.player = player;
                        state.state = ClientState.AUTHENTICATED;
                        sendMessage(client, "Welcome, " + player.name + "!\nyou are logged in");
                    } else {
                        sendMessage(client, "Incorrect password, please try again");
                    }
                    
                    // my previous login password code, now above being updated to the hashes...
                    /*String username = input.trim();
                    Player player = PlayerManager.loadPlayer(state.username);

                    if (player != null && input.equals(player.password)) {
                        state.player = player;
                        state.state = ClientState.AUTHENTICATED;
                        sendMessage(client, "Welcome, " + player.name + "!");
                    } else {
                        sendMessage(client, "Incorrect password, please try again");
                    }*/

                }
            }
    }



   


    // ========================================
    // ACCEPT INCOMING CLIENT CONNECTIONS
    // ========================================

    public static void acceptClient(
            ServerSocketChannel server,
            Selector selector) throws IOException {

        SocketChannel client = server.accept();

        if (client != null) {

            client.configureBlocking(false);

            client.register(
                selector,
                SelectionKey.OP_READ,
                new Client()
            );

            System.out.println(
                "Client connected: " +
                client.getRemoteAddress()
            );
            sendMessage(client, "Thank you for connecting!");
            
        }
    }


    // ========================================
    // RECEIVE INCOMING CLIENT INFORMATION
    // ========================================

    public static void readClient(SelectionKey key)
            throws IOException {

        SocketChannel client = (SocketChannel) key.channel();

        Client state = (Client) key.attachment();

        // Receive incoming network bytes.
        int bytesRead = client.read(state.buffer);

        // check whether the client disconnected
        if (bytesRead == -1) {

            System.out.println(
                "Client disconnected: " +
                client.getRemoteAddress()
            );

            client.close();
            return;
        }

        state.buffer.flip();

        // process incoming characters 
        while (state.buffer.hasRemaining()) {

            char character = (char) state.buffer.get();

            if (character == '\r') {
                continue;
            }

            if (character == '\n') {

                // A complete message has arrived.
                String input = state.message.toString();

                if (state.state != ClientState.AUTHENTICATED) {
                    System.out.println("Client is not authenticated");
                    clientLogin(client, state, input);
                }
                else if (state.state == ClientState.AUTHENTICATED) {
                    handleInput(client, state, input);
                }
                

                state.message.setLength(0);

                
            } else {

                state.message.append(character);
            }
        }

        state.buffer.clear();
    }


    // ========================================
    // SEND OUTGOING CLIENT INFORMATION
    // ========================================

    public static void writeClient(SelectionKey key)
            throws IOException {

        // Reserved for outgoing message functionality.

        // Return to monitoring incoming information.
        key.interestOps(SelectionKey.OP_READ);
    }
}
