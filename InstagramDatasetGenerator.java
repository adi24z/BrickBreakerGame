import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class InstagramDatasetGenerator {

    public static void main(String[] args) {
        // Define parameters
        int numUsers = 5;
        int maxConnections = 5; // Maximum number of connections each user can have
        int maxInterests = 3; // Maximum number of interests each user can have
        String graphFilename = "graph_data.txt";
        String interestsFilename = "user_interests.txt";

        // Generate random user interests
        Map<Integer, List<String>> userInterests = generateUserInterests(numUsers, maxInterests);

        // Generate random user connections
        Map<Integer, List<Integer>> userConnections = generateUserConnections(numUsers, maxConnections);

        // Write user interests to file
        writeUserInterestsToFile(userInterests, interestsFilename);

        // Write user connections to file
        writeUserConnectionsToFile(userConnections, graphFilename);
    }

    private static Map<Integer, List<String>> generateUserInterests(int numUsers, int maxInterests) {
        Map<Integer, List<String>> userInterests = new HashMap<>();
        Random random = new Random();
        for (int userId = 1; userId <= numUsers; userId++) {
            int numInterests = random.nextInt(maxInterests) + 1; // Random number of interests between 1 and maxInterests
            List<String> interests = new ArrayList<>();
            for (int j = 0; j < numInterests; j++) {
                interests.add(getRandomInterest());
            }
            userInterests.put(userId, interests);
        }
        return userInterests;
    }

    private static Map<Integer, List<Integer>> generateUserConnections(int numUsers, int maxConnections) {
        Map<Integer, List<Integer>> userConnections = new HashMap<>();
        Random random = new Random();
        for (int userId = 1; userId <= numUsers; userId++) {
            int numConnections = random.nextInt(maxConnections + 1); // Random number of connections between 0 and maxConnections
            List<Integer> connections = new ArrayList<>();
            for (int i = 0; i < numConnections; i++) {
                int connectedUserId = random.nextInt(numUsers) + 1;
                if (connectedUserId != userId && !connections.contains(connectedUserId)) {
                    connections.add(connectedUserId);
                }
            }
            userConnections.put(userId, connections);
        }
        return userConnections;
    }

    private static String getRandomInterest() {
        String[] interests = {"travel", "photography", "fashion", "food", "fitness", "art"};
        Random random = new Random();
        return interests[random.nextInt(interests.length)];
    }

    private static void writeUserInterestsToFile(Map<Integer, List<String>> userInterests, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Map.Entry<Integer, List<String>> entry : userInterests.entrySet()) {
                StringBuilder line = new StringBuilder();
                line.append(entry.getKey()).append(":");
                for (String interest : entry.getValue()) {
                    line.append(interest).append(",");
                }
                line.deleteCharAt(line.length() - 1); // Remove the last comma
                writer.write(line.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void writeUserConnectionsToFile(Map<Integer, List<Integer>> userConnections, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Map.Entry<Integer, List<Integer>> entry : userConnections.entrySet()) {
                StringBuilder line = new StringBuilder();
                line.append(entry.getKey()).append(":");
                for (int connectedUserId : entry.getValue()) {
                    line.append(connectedUserId).append(",");
                }
                if (!entry.getValue().isEmpty()) {
                    line.deleteCharAt(line.length() - 1); // Remove the last comma
                }
                writer.write(line.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}