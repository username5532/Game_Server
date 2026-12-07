import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.io.IOException;

public class Client {
    // buffer for incoming network bytes
    public ByteBuffer buffer = ByteBuffer.allocate(1024);

    // stores an incomplete message until Enter is pressed 
    public StringBuilder message = new StringBuilder();
 
    public ClientState state = ClientState.MENU; 
    public String username = "";

    public Player player = null;

    // echo a character back to the connected client 
    public void echo(SocketChannel client, char character) throws IOException {
        ByteBuffer output = ByteBuffer.allocate(1);

        output.put((byte) character);
        output.flip();

        client.write(output);
    }

}
