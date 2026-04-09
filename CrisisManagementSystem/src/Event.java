public class Event {
    private String type;
    private String location;
    private int severity;

    public Event(String type, String location, int severity) {
        this.type = type;
        this.location = location;
        this.severity = severity;
    }

    public String getType() { return type; }
    public String getLocation() { return location; }
    public int getSeverity() { return severity; }
}