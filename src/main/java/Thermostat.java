public class Thermostat extends Device {
    private int temperature;

    public Thermostat(String id) {
        super(id, "thermostat");
        this.temperature = 20;
    }

    public int getTemperature() { return temperature; }
    public void setTemperature(int temperature) { this.temperature = temperature; }
}
