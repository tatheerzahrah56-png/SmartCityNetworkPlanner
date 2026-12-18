package smartcity;

public class Location {
    private final String name;
    private final String type;

    public Location(String name, String type) {
        this.name = name.trim();
        this.type = type.trim().toUpperCase();
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public boolean isHospital() { return type.equals("H"); }

    @Override
    public String toString() {
        return name + " (" + (isHospital() ? "Hospital" : "Normal") + ")";
    }
}
