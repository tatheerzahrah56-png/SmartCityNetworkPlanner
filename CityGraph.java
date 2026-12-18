package smartcity;

import java.util.*;

public class CityGraph {
    private static final List<Location> locations = new ArrayList<Location>();
    private final List<List<Road>> adjacency = new ArrayList<List<Road>>();
    private double[][] matrix;

    public static String locationName(int index) {
        if (index < 0 || index >= locations.size()) return "Unknown";
        return locations.get(index).getName();
    }

    public int addLocation(String name, String type) {
        int index = locations.size();
        locations.add(new Location(name, type));
        adjacency.add(new ArrayList<Road>());
        rebuildMatrix();
        return index;
    }

    public Location getLocation(int index) { return locations.get(index); }
    public int size() { return locations.size(); }
    public List<Location> getLocations() { return Collections.unmodifiableList(locations); }

    public void addRoad(int from, int to, double distance) {
        if (from == to || distance <= 0 || from < 0 || to < 0 || from >= size() || to >= size())
            throw new IllegalArgumentException("Invalid road details.");
        removeRoad(from, to);
        Road road = new Road(from, to, distance);
        adjacency.get(from).add(road);
        adjacency.get(to).add(new Road(to, from, distance));
        rebuildMatrix();
    }

    public boolean removeRoad(int from, int to) {
        if (from < 0 || to < 0 || from >= size() || to >= size()) return false;
        boolean removed = adjacency.get(from).removeIf(r -> r.getTo() == to);
        adjacency.get(to).removeIf(r -> r.getTo() == from);
        rebuildMatrix();
        return removed;
    }

    private void rebuildMatrix() {
        int n = size();
        matrix = new double[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(matrix[i], Double.POSITIVE_INFINITY);
            matrix[i][i] = 0;
        }
        for (int i = 0; i < adjacency.size(); i++)
            for (Road road : adjacency.get(i))
                matrix[i][road.getTo()] = road.getDistance();
    }

    public List<Road> getNeighbors(int index) { return adjacency.get(index); }
    public double[][] getMatrix() { return matrix; }

    public List<Road> getUniqueRoads() {
        List<Road> roads = new ArrayList<Road>();
        for (int i = 0; i < size(); i++)
            for (Road r : adjacency.get(i))
                if (i < r.getTo()) roads.add(r);
        return roads;
    }

    public int roadCount() { return getUniqueRoads().size(); }

    public void displayAdjacencyList() {
        System.out.println("\n--- ADJACENCY LIST ---");
        for (int i = 0; i < size(); i++) {
            System.out.print(locationName(i) + " -> ");
            for (Road r : adjacency.get(i))
                System.out.print(locationName(r.getTo()) + "(" + r.getDistance() + " km)  ");
            System.out.println();
        }
    }

    public void displayAdjacencyMatrix() {
        System.out.println("\n--- ADJACENCY MATRIX (km; INF = no direct road) ---");
        System.out.printf("%-16s", "");
        for (int i = 0; i < size(); i++) System.out.printf("%-13s", locationName(i));
        System.out.println();
        for (int i = 0; i < size(); i++) {
            System.out.printf("%-16s", locationName(i));
            for (int j = 0; j < size(); j++) {
                String value = Double.isInfinite(matrix[i][j]) ? "INF" :
                        String.format("%.1f", matrix[i][j]);
                System.out.printf("%-13s", value);
            }
            System.out.println();
        }
    }

    public void displayStats() {
        int busiest = -1, max = -1;
        for (int i = 0; i < size(); i++) {
            if (adjacency.get(i).size() > max) {
                max = adjacency.get(i).size();
                busiest = i;
            }
        }
        System.out.println("Locations: " + size());
        System.out.println("Roads: " + roadCount());
        System.out.println("Busiest junction: " + (busiest < 0 ? "N/A" : locationName(busiest))
                + " (" + Math.max(max, 0) + " connected roads)");
    }
}
