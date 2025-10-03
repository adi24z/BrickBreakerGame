import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;

public class DijkstraInstagram {

    public static void main(String[] args) {
        // Read data from your file and populate graph and userInterests maps
        Map<Integer, List<Integer>> graph = readGraphFromFile("graph_data.txt");
        Map<Integer, List<String>> userInterests = readUserInterestsFromFile("user_interests.txt");



        // Calculate edge weights based on user interests
        Map<String, Double> edgeWeights = new HashMap<>();
        for (int u : graph.keySet()) {
            for (int v : graph.get(u)) {
                double weight = calculateEdgeWeight(userInterests.get(u), userInterests.get(v));
                edgeWeights.put(u + "-" + v, weight);
                System.out.println(u + "-" + v+ ":" +weight);
            }
        }

        // Run Dijkstra's algorithm for content recommendation
        int startUser = 3;
        Map<Integer, Double> shortestPaths = dijkstra(graph, edgeWeights, startUser);

        // Sort and get top 3 closest users
        List<Integer> recommendedUsers = new ArrayList<>(shortestPaths.keySet());
        recommendedUsers.remove(Integer.valueOf(startUser)); // Remove the start user
        recommendedUsers.sort(Comparator.comparingDouble(shortestPaths::get));
        recommendedUsers = recommendedUsers.subList(0, Math.min(3, recommendedUsers.size()));

        // Recommend content based on recommended users
        Set<String> recommendedContent = new HashSet<>();
        for (int user : recommendedUsers) {
            recommendedContent.addAll(userInterests.get(user));
        }

        // Print recommended content
        System.out.println("Recommended content for User " + startUser + ": " + recommendedContent);
    }

    private static double calculateEdgeWeight(List<String> interests1, List<String> interests2) {
        int commonInterests = (int) interests1.stream().filter(interests2::contains).count();
        return 1.0 / (1.0 + commonInterests);
    }

    private static Map<Integer, Double> dijkstra(Map<Integer, List<Integer>> graph, Map<String, Double> edgeWeights, int startNode) {
        Map<Integer, Double> distances = new HashMap<>();
        Set<Integer> visited = new HashSet<>();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(Node::getDistance));
        pq.offer(new Node(startNode, 0.0));
        distances.put(startNode, 0.0);

        while (!pq.isEmpty()) {
            Node currentNode = pq.poll();
            int node = currentNode.getNode();
            if (visited.contains(node)) {
                continue;
            }
            visited.add(node);

            for (int neighbor : graph.getOrDefault(node, Collections.emptyList())) {
                double newDistance = distances.get(node) + edgeWeights.get(node + "-" + neighbor);
                if (!distances.containsKey(neighbor) || newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    pq.offer(new Node(neighbor, newDistance));
                }
            }
        }

        return distances;
    }

    static class Node {
        private final int node;
        private final double distance;

        public Node(int node, double distance) {
            this.node = node;
            this.distance = distance;
        }

        public int getNode() {
            return node;
        }

        public double getDistance() {
            return distance;
        }
    }

    private static Map<Integer, List<Integer>> readGraphFromFile(String filename) {
        Map<Integer, List<Integer>> graph = new HashMap<>();
        try (Scanner scanner = new Scanner(new File(filename))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(":");
                int node = Integer.parseInt(parts[0]);
                String[] neighbors = parts[1].split(",");
                List<Integer> neighborList = new ArrayList<>();
                for (String neighbor : neighbors) {
                    neighborList.add(Integer.parseInt(neighbor));
                }
                graph.put(node, neighborList);
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filename);
            e.printStackTrace();
        }
        return graph;
    }

    private static Map<Integer, List<String>> readUserInterestsFromFile(String filename) {
        Map<Integer, List<String>> userInterests = new HashMap<>();
        try (Scanner scanner = new Scanner(new File(filename))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(":");
                int user = Integer.parseInt(parts[0]);
                String[] interests = parts[1].split(",");
                userInterests.put(user, Arrays.asList(interests));
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filename);
            e.printStackTrace();
        }
        return userInterests;
    }

}


