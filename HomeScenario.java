import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HomeScenario implements Iterable<Command> {
    private final List<Command> commands = new ArrayList<>();

    // 2. Возможность добавить команду
    public void add(Command command) {
        commands.add(command);
    }

    // 3. Реализация интерфейса Iterable
    @Override
    public Iterator<Command> iterator() {
        return commands.iterator();
    }

    // 4.1. Какая команда в сценарии встречается наиболее часто
    public String mostPopularCommand() {
        return commands.stream()
                .map(Command::getName)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // 4.2. Список всех уникальных roomId, в которые добавлялись устройства
    public List<String> getUniqueRoomIdsWithDevices() {
        return commands.stream()
                .filter(c -> c.getName().equals("addDevice") && c.getArgs().length >= 3)
                .map(c -> c.getArgs()[2]) // 3-й аргумент (индекс 2) — это roomId
                .distinct()
                .collect(Collectors.toList());
    }

    // 4.3. Список команд, упорядоченный по частоте появления (от частых к редким)
    public List<String> getCommandsSortedByFrequency() {
        return commands.stream()
                .map(Command::getName)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // 4.4. Список уникальных deviceId, состояние которых менялось
    public List<String> getModifiedDeviceIds() {
        Set<String> modifyingActions = Set.of("turnOn", "turnOff", "setTemperature");
        return commands.stream()
                .filter(c -> modifyingActions.contains(c.getName()) && c.getArgs().length >= 1)
                .map(c -> c.getArgs()[0]) // 1-й аргумент (индекс 0) — это deviceId
                .distinct()
                .collect(Collectors.toList());
    }

    // 4.5. Среднее значение температуры, задаваемое термостатам
    public double getAverageTemperature() {
        return commands.stream()
                .filter(c -> c.getName().equals("setTemperature") && c.getArgs().length >= 2)
                .mapToInt(c -> Integer.parseInt(c.getArgs()[1])) // 2-й аргумент — температура
                .average()
                .orElse(0.0);
    }
}
