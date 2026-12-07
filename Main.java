
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.*;
import java.util.Iterator;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets; 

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
                    } else if (signingUp && !PlayerManager.playerExists(username)) {
                        sendMessage(client, "Player not found. Please try another username: ");
                    } else {
                        state.username = username;
                        state.state = signingUp ? ClientState.REGISTER_PASSWORD : ClientState.LOGIN_PASSWORD;
                        sendMessage(client, signingUp ? "Choose a Password: " : "Enter your password: ");
                    }
                }
            }
    }



    public static void clientLogin__(SocketChannel client, Client state, String input) throws IOException {
        System.out.println("[+] Received from client: " + input);
        //System.out.println("Current State: " + state.state);
        System.out.println(state.state.name());
        sendMessage(client, ("Current State: " + state.state.name()));
        sendMessage(client, ("To login, just enter the following \"1 john 2 toor\" entering each as a seperate line"));
        if (state.state == ClientState.MENU) {
            
            if (input.equals("1")) {
                state.state = ClientState.LOGIN_USERNAME;
                System.out.println("Client selected login");
            }
        } else if (state.state == ClientState.LOGIN_USERNAME) {
            state.username = input; 
            state.state = ClientState.LOGIN_PASSWORD;
            System.out.println("Username: " + state.username);
        } else if (state.state == ClientState.LOGIN_PASSWORD) {
            if (input.equals("toor")) {
                if (PlayerManager.playerExists(state.username)) {
                    // load the players persistent data
                    state.player = PlayerManager.loadPlayer(state.username);

                    // authenticate the client
                    state.state = ClientState.AUTHENTICATED;

                    sendMessage(client, "Login successful!");
                    sendMessage(client, "Welcome, " + state.player.name);
                } else {
                    sendMessage(client, "Player does not exist");
                    state.state = ClientState.LOGIN_USERNAME;
                    sendMessage(client, "Enter your username: ");
                } 
            } else {
                System.out.println("Incorrect password. Try again");
            }
        } else if (state.state == ClientState.AUTHENTICATED) {
            System.out.println(state.username + ": " + input);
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
