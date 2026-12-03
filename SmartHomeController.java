import java.util.ArrayList;

public class SmartHomeController implements ISmartHomeController {
    boolean isInitialized = false;
    ArrayList<Room> rooms = new ArrayList<>();
    ArrayList<Device> allDevices = new ArrayList<>();
    ArrayList<Command> history = new ArrayList<>();

    @Override
    public void exec(Command c) {
        if (c == null) return;

        history.add(c);
        String action = c.getName();
        String[] parts = c.getArgs();

        if (action.equals("initHome")) {
            isInitialized = true;
            System.out.println("Дом инициализирован.");
            return;
        }

        if (!isInitialized) {
            System.out.println("Ошибка: Сначала нужно инициализировать дом (initHome).");
            return;
        }

        if (action.equals("addRoom")) {
            String roomId = parts[0];
            String name = parts[1];
            rooms.add(new Room(roomId, name));
            System.out.println("Добавлена комната: " + name);

        } else if (action.equals("addDevice")) {
            String deviceId = parts[0];
            String type = parts[1];
            String roomId = parts[2];

            Room targetRoom = null;
            for (Room r : rooms) {
                if (r.id.equals(roomId)) {
                    targetRoom = r;
                    break;
                }
            }

            if (targetRoom != null) {
                Device newDevice;
                if (type.equals("lamp")) {
                    newDevice = new Lamp(deviceId);
                } else if (type.equals("thermostat")) {
                    newDevice = new Thermostat(deviceId);
                } else {
                    System.out.println("Ошибка: Неизвестный тип устройства " + type);
                    return;
                }

                targetRoom.devices.add(newDevice);
                allDevices.add(newDevice);
                System.out.println("Устройство " + deviceId + " добавлено в " + targetRoom.name);
            } else {
                System.out.println("Ошибка: Комната " + roomId + " не найдена.");
            }

        } else if (action.equals("turnOn")) {
            String deviceId = parts[0];
            Device d = findDevice(deviceId);
            if (d != null) {
                d.isOn = true;
                System.out.println("Устройство " + deviceId + " включено.");
            }

        } else if (action.equals("turnOff")) {
            String deviceId = parts[0];
            Device d = findDevice(deviceId);
            if (d != null) {
                d.isOn = false;
                System.out.println("Устройство " + deviceId + " выключено.");
            }

        } else if (action.equals("setTemperature")) {
            String deviceId = parts[0];
            int value = Integer.parseInt(parts[1]);

            Device d = findDevice(deviceId);
            if (d != null) {
                if (d instanceof Thermostat) {
                    Thermostat t = (Thermostat) d;
                    t.temperature = value;
                    System.out.println("Для " + deviceId + " задана температура " + value);
                } else {
                    System.out.println("Ошибка: устройство " + deviceId + " не является термостатом!");
                }
            }

        } else if (action.equals("print")) {
            System.out.println("\n--- СОСТОЯНИЕ ДОМА ---");
            for (Room r : rooms) {
                System.out.println("Комната: " + r.name);
                for (Device d : r.devices) {
                    String status = d.isOn ? "ВКЛ" : "ВЫКЛ";
                    if (d instanceof Thermostat) {
                        Thermostat t = (Thermostat) d;
                        System.out.println("  - [" + d.type + "] " + d.id + " (" + status + ", " + t.temperature + "°C)");
                    } else {
                        System.out.println("  - [" + d.type + "] " + d.id + " (" + status + ")");
                    }
                }
            }
            System.out.println("----------------------\n");
        } else {
            System.out.println("Неизвестная команда: " + action);
        }
    }

    private Device findDevice(String id) {
        for (Device d : allDevices) {
            if (d.id.equals(id)) {
                return d;
            }
        }
        System.out.println("Ошибка: Устройство " + id + " не найдено.");
        return null;
    }
}
