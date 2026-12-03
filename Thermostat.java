public class Thermostat extends Device {
    int temperature;

    public Thermostat(String id) {
        super(id, "thermostat");
        this.temperature = 20; 
    }
}
