package smartcity;

import java.io.*;
import java.util.*;

public class CityFileLoader {
    public static void load(String path, CityGraph graph, CustomHashTable directory) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String first = reader.readLine();
            if (first == null) throw new IOException("city.txt is empty.");
            String[] counts = first.trim().split("\\s+");
            if (counts.length < 2) throw new IOException("First line must contain location and road counts.");
            int locationCount = Integer.parseInt(counts[0]);
            int roadCount = Integer.parseInt(counts[1]);

            for (int i = 0; i < locationCount; i++) {
                String line = reader.readLine();
                if (line == null) throw new IOException("Missing location line.");
                String[] parts = line.trim().split("\\s+");
                if (parts.length < 2) throw new IOException("Invalid location line: " + line);
                int index = graph.addLocation(parts[0], parts[1]);
                directory.put(parts[0], index);
            }

            for (int i = 0; i < roadCount; i++) {
                String line = reader.readLine();
                if (line == null) throw new IOException("Missing road line.");
                String[] parts = line.trim().split("\\s+");
                if (parts.length < 3) throw new IOException("Invalid road line: " + line);
                Integer from = directory.get(parts[0]);
                Integer to = directory.get(parts[1]);
                if (from == null || to == null) throw new IOException("Unknown location in road: " + line);
                graph.addRoad(from, to, Double.parseDouble(parts[2]));
            }
        }
    }
}
