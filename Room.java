import java.util.ArrayList;

public class Room {
    String id;
    String name;
    ArrayList<Device> devices; // Список устройств в этой комнате

    public Room(String id, String name) {
        this.id = id;
        this.name = name;
        this.devices = new ArrayList<>();
    }
}
