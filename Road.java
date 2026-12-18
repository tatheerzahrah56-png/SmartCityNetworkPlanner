package smartcity;

public class Road {
    private final int from;
    private final int to;
    private final double distance;

    public Road(int from, int to, double distance) {
        this.from = from;
        this.to = to;
        this.distance = distance;
    }

    public int getFrom() { return from; }
    public int getTo() { return to; }
    public double getDistance() { return distance; }

    @Override
    public String toString() {
        return String.format("%s <-> %s : %.2f km",
                CityGraph.locationName(from), CityGraph.locationName(to), distance);
    }
}
