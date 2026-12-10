import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HomeScenario implements Iterable<Command> {
    private final List<Command> commands = new ArrayList<>();

    public void add(Command command) { commands.add(command); }
    public List<Command> getCommands() { return commands; }

    public void remove(int index) {
        if (index >= 0 && index < commands.size()) commands.remove(index);
    }

    public void moveUp(int index) {
        if (index > 0 && index < commands.size()) Collections.swap(commands, index, index - 1);
    }

    public void moveDown(int index) {
        if (index >= 0 && index < commands.size() - 1) Collections.swap(commands, index, index + 1);
    }

    @Override
    public Iterator<Command> iterator() { return commands.iterator(); }

    public String mostPopularCommand() {
        return commands.stream()
                .map(Command::getName)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public List<String> getUniqueRoomIdsWithDevices() {
        return commands.stream()
                .filter(c -> c.getName().equals("addDevice") && c.getArgs().length >= 3)
                .map(c -> c.getArgs()[2])
                .distinct()
                .collect(Collectors.toList());
    }

    public Map<String, Long> getCommandFrequencies() {
        return commands.stream()
                .map(Command::getName)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    public List<String> getModifiedDeviceIds() {
        Set<String> modifyingActions = Set.of("turnOn", "turnOff", "setTemperature");
        return commands.stream()
                .filter(c -> modifyingActions.contains(c.getName()) && c.getArgs().length >= 1)
                .map(c -> c.getArgs()[0])
                .distinct()
                .collect(Collectors.toList());
    }

    public double getAverageTemperature() {
        return commands.stream()
                .filter(c -> c.getName().equals("setTemperature") && c.getArgs().length >= 2)
                .mapToInt(c -> {
                    try {
                        return Integer.parseInt(c.getArgs()[1]);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .average()
                .orElse(0.0);
    }
}
