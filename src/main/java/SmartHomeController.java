import java.util.ArrayList;
import java.util.List;

public class SmartHomeController implements ISmartHomeController {
    private boolean isInitialized = false;
    private final List<Room> rooms = new ArrayList<>();
    private final List<Device> allDevices = new ArrayList<>();
    private final List<Command> history = new ArrayList<>();

    public boolean isInitialized() { return isInitialized; }
    public List<Room> getRooms() { return rooms; }

    public void reset() {
        isInitialized = false;
        rooms.clear();
        allDevices.clear();
        history.clear();
    }

    @Override
    public void exec(Command c) {
        if (c == null) return;
        history.add(c);
        String action = c.getName();
        String[] parts = c.getArgs();

        if (action.equals("initHome")) {
            isInitialized = true;
            return;
        }

        if (!isInitialized) return;

        if (action.equals("addRoom") && parts.length >= 2) {
            rooms.add(new Room(parts[0], parts[1]));
        } else if (action.equals("addDevice") && parts.length >= 3) {
            String deviceId = parts[0];
            String type = parts[1];
            String roomId = parts[2];

            Room targetRoom = rooms.stream()
                    .filter(r -> r.getId().equals(roomId))
                    .findFirst()
                    .orElse(null);

            if (targetRoom != null) {
                Device newDevice = null;
                if (type.equals("lamp")) newDevice = new Lamp(deviceId);
                else if (type.equals("thermostat")) newDevice = new Thermostat(deviceId);

                if (newDevice != null) {
                    targetRoom.getDevices().add(newDevice);
                    allDevices.add(newDevice);
                }
            }
        } else if (action.equals("turnOn") && parts.length >= 1) {
            Device d = findDevice(parts[0]);
            if (d != null) d.isOn = true;
        } else if (action.equals("turnOff") && parts.length >= 1) {
            Device d = findDevice(parts[0]);
            if (d != null) d.isOn = false;
        } else if (action.equals("setTemperature") && parts.length >= 2) {
            Device d = findDevice(parts[0]);
            if (d instanceof Thermostat) {
                try {
                    ((Thermostat) d).setTemperature(Integer.parseInt(parts[1]));
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private Device findDevice(String id) {
        return allDevices.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
