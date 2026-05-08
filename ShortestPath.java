import java.util.*;
import java.io.*;

public class ShortestPath {
    static Map<String, List<String[]>> graph = new HashMap<>();

    public static void main(String[] args) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            // Read start and end nodes natively
            String startEndLine = reader.readLine();
            if (startEndLine == null || startEndLine.trim().isEmpty())
                return;

            String[] startEnd = startEndLine.trim().split(" ");
            String start = startEnd[0];
            String end = startEnd.length > 1 ? startEnd[1] : null;
            if (end != null && end.equals("null"))
                end = null;

            // Replicate exactly the logic you had for buildGraph by reading edges until EOF
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;
                String[] parts = line.split(" ");
                if (parts.length >= 3) {
                    addEdge(parts[0], parts[1], parts[2]);
                    // As per your Java algorithm, we add bi-directional edges natively here
                    addEdge(parts[1], parts[0], parts[2]);
                }
            }

            findAndPrintPath(start, end);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void addEdge(String from, String to, String weight) {
        if (!graph.containsKey(from)) {
            graph.put(from, new ArrayList<>());
        }
        graph.get(from).add(new String[] { to, weight });
    }

    static void findAndPrintPath(String start, String end) {
        Map<String, Integer> distance = new HashMap<>();
        Map<String, String> cameFrom = new HashMap<>();
        Set<String> visited = new HashSet<>();
        PriorityQueue<String> queue = new PriorityQueue<>((a, b) -> distance.get(a) - distance.get(b));

        for (String node : graph.keySet()) {
            distance.put(node, 999999);
        }

        // Ensure starting point is covered even if disconnected
        if (!distance.containsKey(start))
            distance.put(start, 999999);
        distance.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (visited.contains(current))
                continue;
            visited.add(current);

            List<String[]> neighbors = graph.getOrDefault(current, new ArrayList<>());
            for (String[] neighbor : neighbors) {
                String nextNode = neighbor[0];
                int edgeWeight = Integer.parseInt(neighbor[1]);
                int newDist = distance.get(current) + edgeWeight;

                if (!distance.containsKey(nextNode))
                    distance.put(nextNode, 999999);
                if (newDist < distance.get(nextNode)) {
                    distance.put(nextNode, newDist);
                    cameFrom.put(nextNode, current);
                    queue.add(nextNode);
                }
            }
        }

        // Print outputs in an extremely simple parsable format since Python reads from
        // stdout
        // NODE|DISTANCE|PATH
        if (end != null) {
            printResultForNode(end, distance, cameFrom, start);
        } else {
            for (String node : graph.keySet()) {
                printResultForNode(node, distance, cameFrom, start);
            }
        }
    }

    static void printResultForNode(String node, Map<String, Integer> distance, Map<String, String> cameFrom,
            String start) {
        int dist = distance.getOrDefault(node, 999999);
        if (dist == 999999) {
            System.out.println(node + "|Unreachable|");
            return;
        }
        String path = buildPathForPython(cameFrom, start, node);
        System.out.println(node + "|" + dist + "|" + path);
    }

    static String buildPathForPython(Map<String, String> cameFrom, String start, String end) {
        List<String> path = new ArrayList<>();
        String current = end;
        while (current != null) {
            path.add(current);
            current = cameFrom.get(current);
        }
        Collections.reverse(path);

        // Build comma-separated path to help Python seamlessly split inside app.py
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0)
                result.append(",");
            result.append(path.get(i));
        }
        return result.toString();
    }
}
