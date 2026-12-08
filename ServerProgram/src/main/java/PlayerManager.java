import com.google.gson.Gson; 
import com.google.gson.GsonBuilder; 

import java.nio.file.Files; 
import java.nio.file.Path; 
import java.io.IOException; 

public class PlayerManager {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    // determine where a players file is stored
    private static Path getPlayerPath(String name) {
        if (!name.matches("[a-zA-Z0-9_]{1,24}")) {
            throw new IllegalArgumentException("Invalid player name");
        }
        return Path.of("players", name + ".json");
    }

    // check whether a player already exists 
    public static boolean playerExists(String name) {
        return Files.exists(getPlayerPath(name));
    }

    // save a player to disk 
    public static void savePlayer(Player player) throws IOException {
        Files.createDirectories(Path.of("players"));

        String json = gson.toJson(player);

        Files.writeString(getPlayerPath(player.name), json);

        System.out.println("Saved player: " + player.name);
    }

    // load an existing player from disk 
    public static Player loadPlayer(String name) throws IOException {
        String json = Files.readString(getPlayerPath(name));

        Player player = gson.fromJson(json, Player.class);

        return player; 
    }

    
}
