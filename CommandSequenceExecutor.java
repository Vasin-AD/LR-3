public class CommandSequenceExecutor {
    SmartHomeController controller = new SmartHomeController();

    public void run(String[] commands) {
        for (String cmd : commands) {
            System.out.println("> " + cmd);
            controller.executeCommand(cmd);
        }
    }
}
