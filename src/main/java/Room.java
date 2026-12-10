import java.util.ArrayList;
import java.util.List;

public class Room {
    private final String id;
    private final String name;
    private final List<Device> devices;

    public Room(String id, String name) {
        this.id = id;
        this.name = name;
        this.devices = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Device> getDevices() { return devices; }
}
