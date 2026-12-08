import java.util.ArrayList; 

public class Player {
    public String name; 
    public String passwordHash; 
    public int roomID;
    public ArrayList<String> items; 
    public int money; 

    public Player(String name) {
        this.name = name; 
        this.roomID = 1;
        this.items = new ArrayList<>();
        this.money = 100; 
    }
}
