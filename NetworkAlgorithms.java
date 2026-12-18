package smartcity;

import java.util.*;

public class NetworkAlgorithms {
    private final CityGraph graph;

    public NetworkAlgorithms(CityGraph graph) { this.graph = graph; }

    public List<Integer> bfs(int start) {
        List<Integer> order = new ArrayList<Integer>();
        boolean[] visited = new boolean[graph.size()];
        Queue<Integer> queue = new LinkedList<Integer>();
        visited[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int u = queue.remove();
            order.add(u);
            for (Road r : graph.getNeighbors(u)) {
                int v = r.getTo();
                if (!visited[v]) { visited[v] = true; queue.add(v); }
            }
        }
        return order;
    }

    public List<Integer> dfs(int start) {
        List<Integer> order = new ArrayList<Integer>();
        boolean[] visited = new boolean[graph.size()];
        dfsVisit(start, visited, order);
        return order;
    }

    private void dfsVisit(int u, boolean[] visited, List<Integer> order) {
        visited[u] = true;
        order.add(u);
        for (Road r : graph.getNeighbors(u))
            if (!visited[r.getTo()]) dfsVisit(r.getTo(), visited, order);
    }

    public List<List<Integer>> components() {
        List<List<Integer>> result = new ArrayList<List<Integer>>();
        boolean[] visited = new boolean[graph.size()];
        for (int i = 0; i < graph.size(); i++) {
            if (!visited[i]) {
                List<Integer> component = new ArrayList<Integer>();
                Queue<Integer> q = new LinkedList<Integer>();
                q.add(i); visited[i] = true;
                while (!q.isEmpty()) {
                    int u = q.remove(); component.add(u);
                    for (Road r : graph.getNeighbors(u))
                        if (!visited[r.getTo()]) { visited[r.getTo()] = true; q.add(r.getTo()); }
                }
                result.add(component);
            }
        }
        return result;
    }

    public int fewestRoads(int start, int end) {
        int[] distance = new int[graph.size()];
        Arrays.fill(distance, -1);
        Queue<Integer> q = new LinkedList<Integer>();
        q.add(start); distance[start] = 0;
        while (!q.isEmpty()) {
            int u = q.remove();
            if (u == end) return distance[u];
            for (Road r : graph.getNeighbors(u)) {
                int v = r.getTo();
                if (distance[v] == -1) { distance[v] = distance[u] + 1; q.add(v); }
            }
        }
        return -1;
    }

    public List<Road> kruskal() {
        List<Road> all = new ArrayList<Road>(graph.getUniqueRoads());
        all.sort(Comparator.comparingDouble(Road::getDistance));
        DisjointSet ds = new DisjointSet(graph.size());
        List<Road> chosen = new ArrayList<Road>();
        System.out.println("\n--- KRUSKAL DECISIONS ---");
        for (Road r : all) {
            if (ds.union(r.getFrom(), r.getTo())) {
                chosen.add(r);
                System.out.println("ACCEPTED: " + r + " (connects two components)");
            } else {
                System.out.println("REJECTED: " + r + " (would create a cycle)");
            }
        }
        return chosen;
    }

    public List<Road> prim(int start) {
        boolean[] visited = new boolean[graph.size()];
        MinHeap heap = new MinHeap();
        List<Road> chosen = new ArrayList<Road>();
        visited[start] = true;
        for (Road r : graph.getNeighbors(start)) heap.add(r);
        while (!heap.isEmpty() && chosen.size() < graph.size() - 1) {
            Road r = heap.removeMin();
            if (visited[r.getTo()]) continue;
            visited[r.getTo()] = true;
            chosen.add(r);
            for (Road next : graph.getNeighbors(r.getTo()))
                if (!visited[next.getTo()]) heap.add(next);
        }
        return chosen;
    }

    public double[] dijkstra(int start, int[] previous) {
        int n = graph.size();
        double[] dist = new double[n];
        boolean[] done = new boolean[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        dist[start] = 0;
        for (int count = 0; count < n; count++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (!done[i] && (u == -1 || dist[i] < dist[u])) u = i;
            if (u == -1 || Double.isInfinite(dist[u])) break;
            done[u] = true;
            for (Road r : graph.getNeighbors(u)) {
                int v = r.getTo();
                if (!done[v] && dist[u] + r.getDistance() < dist[v]) {
                    dist[v] = dist[u] + r.getDistance();
                    previous[v] = u;
                }
            }
        }
        return dist;
    }

    public List<Road> shortestPathEdges(int start, int end) {
        int[] previous = new int[graph.size()];
        double[] dist = dijkstra(start, previous);
        List<Road> path = new ArrayList<Road>();
        if (Double.isInfinite(dist[end])) return path;
        int current = end;
        while (current != start) {
            int p = previous[current];
            if (p == -1) return new ArrayList<Road>();
            double d = 0;
            for (Road r : graph.getNeighbors(p))
                if (r.getTo() == current) { d = r.getDistance(); break; }
            path.add(new Road(p, current, d));
            current = p;
        }
        Collections.reverse(path);
        return path;
    }

    public double[][] floydWarshall() {
        int n = graph.size();
        double[][] d = new double[n][n];
        double[][] matrix = graph.getMatrix();
        for (int i = 0; i < n; i++) d[i] = Arrays.copyOf(matrix[i], n);
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        return d;
    }

    public static double totalLength(List<Road> roads) {
        double total = 0;
        for (Road r : roads) total += r.getDistance();
        return total;
    }
}
