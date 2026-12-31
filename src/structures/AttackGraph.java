package structures;

import java.util.*;

public class AttackGraph {
    private Map<String, List<String>> adjList = new HashMap<>();

    // Add Vertex & Edge
    public void addEdge(String from, String to) {
        adjList.putIfAbsent(from, new ArrayList<>());
        adjList.putIfAbsent(to, new ArrayList<>());
        if (!adjList.get(from).contains(to)) {
            adjList.get(from).add(to);
        }
    }

    // Display
    public void displayGraph() {
        System.out.println("--- [Graph] Attack & Lateral Movement Map (IP -> User -> Host) ---");
        for (Map.Entry<String, List<String>> entry : adjList.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                System.out.println("  " + entry.getKey() + " ===> " + entry.getValue());
            }
        }
    }

    // Search (BFS Path Finder for Lateral Movement)
    public List<String> findAttackPathBFS(String start, String target) {
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) return Collections.emptyList();
        Queue<String> queue = new LinkedList<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            if (curr.equals(target)) {
                List<String> path = new LinkedList<>();
                for (String at = target; at != null; at = parent.get(at)) {
                    path.add(0, at);
                }
                return path;
            }
            for (String neighbor : adjList.getOrDefault(curr, Collections.emptyList())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, curr);
                    queue.add(neighbor);
                }
            }
        }
        return Collections.emptyList();
    }

    // Delete Edge
    public boolean deleteEdge(String from, String to) {
        if (!adjList.containsKey(from)) return false;
        return adjList.get(from).remove(to);
    }
}