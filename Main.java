package smartcity;

import java.io.File;
import java.util.*;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final CityGraph graph = new CityGraph();
    private static final CustomHashTable directory = new CustomHashTable(23);
    private static NetworkAlgorithms algorithms;

    public static void main(String[] args) {
        try {
            String path = "data" + File.separator + "city.txt";
            CityFileLoader.load(path, graph, directory);
            algorithms = new NetworkAlgorithms(graph);
            System.out.println("======================================");
            System.out.println("       SMART CITY NETWORK PLANNER");
            System.out.println("======================================");
            System.out.println("Loaded " + graph.size() + " locations and " + graph.roadCount() + " roads.");
            mainMenu();
        } catch (Exception e) {
            System.out.println("Could not load data/city.txt: " + e.getMessage());
            System.out.println("Make sure the data folder is beside src and city.txt is inside it.");
        }
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph)");
            System.out.println("3. Network Check (BFS and DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal and Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1: directoryMenu(); break;
                case 2: mapMenu(); break;
                case 3: networkMenu(); break;
                case 4: fibreMenu(); break;
                case 5: emergencyMenu(); break;
                case 6: fireMenu(); break;
                case 0: System.out.println("Program closed."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void directoryMenu() {
        while (true) {
            System.out.println("\n--- LOCATION DIRECTORY ---");
            System.out.println("1. Search location");
            System.out.println("2. Add location");
            System.out.println("3. Delete location");
            System.out.println("4. Display hash table");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int i = findLocation(readLine("Location name: "));
                if (i == -1) System.out.println("Location not found.");
                else {
                    System.out.println(graph.getLocation(i));
                    System.out.println("Connected roads:");
                    for (Road r : graph.getNeighbors(i)) System.out.println("  " + r);
                }
            } else if (c == 2) {
                String name = readLine("New location name (no spaces; use _): ");
                if (directory.get(name) != null) { System.out.println("Already exists."); continue; }
                String type = readLine("Type (H hospital / N normal): ").toUpperCase();
                if (!type.equals("H") && !type.equals("N")) { System.out.println("Use H or N."); continue; }
                int index = graph.addLocation(name, type);
                directory.put(name, index);
                System.out.println("Location added.");
            } else if (c == 3) {
                System.out.println("Deletion is disabled when roads are connected, to protect graph indexes.");
                System.out.println("Remove its roads first; full deletion requires rebuilding the city file.");
            } else if (c == 4) directory.display();
            else System.out.println("Invalid choice.");
        }
    }

    private static void mapMenu() {
        while (true) {
            System.out.println("\n--- CITY MAP ---");
            System.out.println("1. Display adjacency list");
            System.out.println("2. Display adjacency matrix");
            System.out.println("3. Add road");
            System.out.println("4. Remove road");
            System.out.println("5. City statistics");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) graph.displayAdjacencyList();
            else if (c == 2) graph.displayAdjacencyMatrix();
            else if (c == 3 || c == 4) {
                int a = findLocation(readLine("From location: "));
                int b = findLocation(readLine("To location: "));
                if (a == -1 || b == -1) { System.out.println("Location not found."); continue; }
                if (c == 3) {
                    double d = readDouble("Distance in km: ");
                    try { graph.addRoad(a, b, d); System.out.println("Road added."); }
                    catch (IllegalArgumentException ex) { System.out.println(ex.getMessage()); }
                } else System.out.println(graph.removeRoad(a, b) ? "Road removed." : "Road not found.");
            } else if (c == 5) graph.displayStats();
            else System.out.println("Invalid choice.");
        }
    }

    private static void networkMenu() {
        int start = findLocation(readLine("Start location: "));
        if (start == -1) { System.out.println("Location not found."); return; }
        System.out.println("BFS: " + names(algorithms.bfs(start)));
        System.out.println("DFS: " + names(algorithms.dfs(start)));
        List<List<Integer>> components = algorithms.components();
        System.out.println("Whole city connected? " + (components.size() == 1 ? "YES" : "NO"));
        if (components.size() > 1) {
            for (int i = 0; i < components.size(); i++)
                System.out.println("Area " + (i + 1) + ": " + names(components.get(i)));
        }
        int a = findLocation(readLine("First location for fewest-roads query: "));
        int b = findLocation(readLine("Second location: "));
        if (a != -1 && b != -1) {
            int roads = algorithms.fewestRoads(a, b);
            System.out.println(roads == -1 ? "No route exists." : "Fewest roads: " + roads);
        }
    }

    private static void fibreMenu() {
        int start = findLocation(readLine("Central office for Prim: "));
        if (start == -1) { System.out.println("Location not found."); return; }
        List<Road> kruskal = algorithms.kruskal();
        List<Road> prim = algorithms.prim(start);
        System.out.println("\nKruskal selected roads:");
        for (Road r : kruskal) System.out.println(r);
        System.out.printf("Kruskal total: %.2f km%n", NetworkAlgorithms.totalLength(kruskal));
        System.out.println("\nPrim selected roads:");
        for (Road r : prim) System.out.println(r);
        System.out.printf("Prim total: %.2f km%n", NetworkAlgorithms.totalLength(prim));
        if (kruskal.size() != graph.size() - 1 || prim.size() != graph.size() - 1)
            System.out.println("WARNING: The city graph is disconnected; a spanning tree cannot cover every location.");
        else System.out.println("Totals equal? " +
                (Math.abs(NetworkAlgorithms.totalLength(kruskal) - NetworkAlgorithms.totalLength(prim)) < 0.0001));
    }

    private static void emergencyMenu() {
        int emergency = findLocation(readLine("Emergency location: "));
        if (emergency == -1) { System.out.println("Location not found."); return; }
        int nearestHospital = -1;
        double best = Double.POSITIVE_INFINITY;
        for (int i = 0; i < graph.size(); i++) {
            if (graph.getLocation(i).isHospital()) {
                int[] previous = new int[graph.size()];
                double[] dist = algorithms.dijkstra(i, previous);
                if (dist[emergency] < best) { best = dist[emergency]; nearestHospital = i; }
            }
        }
        if (nearestHospital == -1 || Double.isInfinite(best)) {
            System.out.println("No hospital can reach this location.");
            return;
        }
        System.out.println("Nearest hospital: " + CityGraph.locationName(nearestHospital));
        printPath(nearestHospital, emergency);
        System.out.printf("Distance: %.2f km%n", best);
        String answer = readLine("Close a road before recalculating? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            int a = findLocation(readLine("Road endpoint 1: "));
            int b = findLocation(readLine("Road endpoint 2: "));
            if (a == -1 || b == -1 || !graph.removeRoad(a, b)) {
                System.out.println("Road not found.");
            } else {
                int[] previous = new int[graph.size()];
                double[] dist = algorithms.dijkstra(nearestHospital, previous);
                if (Double.isInfinite(dist[emergency])) System.out.println("No route is available after closure.");
                else {
                    printPath(nearestHospital, emergency);
                    System.out.printf("New distance: %.2f km%n", dist[emergency]);
                    System.out.printf("Change: %.2f km%n", dist[emergency] - best);
                }
            }
        }
    }

    private static void fireMenu() {
        double[][] d = algorithms.floydWarshall();
        System.out.println("\n--- ALL-PAIRS SHORTEST DISTANCES (km) ---");
        System.out.printf("%-16s", "");
        for (int i = 0; i < graph.size(); i++) System.out.printf("%-12s", CityGraph.locationName(i));
        System.out.println();
        for (int i = 0; i < graph.size(); i++) {
            System.out.printf("%-16s", CityGraph.locationName(i));
            for (int j = 0; j < graph.size(); j++)
                System.out.printf("%-12s", Double.isInfinite(d[i][j]) ? "INF" : String.format("%.1f", d[i][j]));
            System.out.println();
        }
        int a = findLocation(readLine("Path start: "));
        int b = findLocation(readLine("Path destination: "));
        if (a != -1 && b != -1) {
            if (Double.isInfinite(d[a][b])) System.out.println("No path exists.");
            else {
                printPath(a, b);
                System.out.printf("Distance: %.2f km%n", d[a][b]);
            }
        }
        int best = -1;
        double bestEccentricity = Double.POSITIVE_INFINITY;
        for (int i = 0; i < graph.size(); i++) {
            double farthest = 0;
            for (int j = 0; j < graph.size(); j++) farthest = Math.max(farthest, d[i][j]);
            if (farthest < bestEccentricity) { bestEccentricity = farthest; best = i; }
        }
        if (best == -1 || Double.isInfinite(bestEccentricity))
            System.out.println("No single location can reach every other location; connect the city first.");
        else System.out.println("Recommended fire station: " + CityGraph.locationName(best)
                + " (farthest location is " + String.format("%.2f", bestEccentricity) + " km away)");
    }

    private static void printPath(int start, int end) {
        List<Road> edges = algorithms.shortestPathEdges(start, end);
        if (start == end) { System.out.println(CityGraph.locationName(start)); return; }
        if (edges.isEmpty()) { System.out.println("No route exists."); return; }
        System.out.print(CityGraph.locationName(start));
        for (Road r : edges) System.out.print(" -> " + CityGraph.locationName(r.getTo()));
        System.out.println();
    }

    private static int findLocation(String name) {
        Integer index = directory.get(name);
        return index == null ? -1 : index;
    }

    private static String names(List<Integer> indexes) {
        List<String> result = new ArrayList<String>();
        for (int i : indexes) result.add(CityGraph.locationName(i));
        return result.toString();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(input.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(input.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
}
