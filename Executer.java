public class Executer {
    private final ISmartHomeController controller;

    public Executer(ISmartHomeController controller) {
        this.controller = controller;
    }

    public void run(HomeScenario scenario) {
        for (Command c : scenario) {
            controller.exec(c);
        }
    }
}
