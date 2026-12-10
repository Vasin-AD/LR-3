public class Device {
    protected String id;
    protected String type;
    protected boolean isOn;

    public Device(String id, String type) {
        this.id = id;
        this.type = type;
        this.isOn = false;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public boolean isOn() { return isOn; }
}
