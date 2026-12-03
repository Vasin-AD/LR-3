public class Main {
    public static void main(String[] args) {
        HomeScenario scenario = new HomeScenario();

        scenario.add(new Command("initHome"));
        scenario.add(new Command("addRoom", "room1", "livingRoom"));
        scenario.add(new Command("addDevice", "light1", "lamp", "room1"));
        scenario.add(new Command("addDevice", "thermo1", "thermostat", "room1"));
        scenario.add(new Command("turnOn", "light1"));
        scenario.add(new Command("setTemperature", "thermo1", "22"));
        scenario.add(new Command("print"));

        // Вывод всех команд сценария (проверка Iterable)
        for (Command c : scenario) {
            System.out.println(c);
        }

        // Проверка запросов Stream API
        System.out.println(scenario.mostPopularCommand());      // addDevice
        System.out.println(scenario.getAverageTemperature());   // 22.0

        // Остальные запросы из задания (для демонстрации)
        System.out.println("Уникальные комнаты: " + scenario.getUniqueRoomIdsWithDevices());
        System.out.println("Команды по частоте: " + scenario.getCommandsSortedByFrequency());
        System.out.println("Измененные устройства: " + scenario.getModifiedDeviceIds());

        // Запуск сценария через Executer (как в примере)
        System.out.println("\n--- Запуск сценария ---");
        ISmartHomeController controller = new SmartHomeController();
        Executer exec = new Executer(controller);
        exec.run(scenario);
    }
}
