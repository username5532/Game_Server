import java.io.IOException;

public class Test {
    public static void main(String[] args) throws IOException {
        //Player player = new Player("john");
        Player player = PlayerManager.loadPlayer("john");

        player.money += 20;
        player.items.add("soil");
        player.items.add("seed");
        player.roomID = 3;

        PlayerManager.savePlayer(player);

        Player loadedPlayer = PlayerManager.loadPlayer("john");        

        System.out.println("Name: " + loadedPlayer.name);
        System.out.println("Room ID: " + loadedPlayer.roomID);
        System.out.println("Items: " + loadedPlayer.items);
        System.out.println("Money: " + loadedPlayer.money);
    }
}
