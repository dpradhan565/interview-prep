
class BiPartiteDFS {

    public static void main(String[] args) {
        // Example graph represented as an adjacency list
        // Each index represents a node, and the array at that index contains its neighbors
        // For example, node 0 is connected to nodes 1 and 2

        int[][] graph = {
            {1, 2}, // Node 0 is connected to nodes 1 and 2
            {0, 3}, // Node 1 is connected to nodes 0 and 3
            {0}, // Node 2 is connected to node 0
            {1} // Node 3 is connected to node 1
        };

        int n = graph.length;
        int m = graph[0].length;
        int[] colored = new int[n];
        for (int i = 0; i < n; i++) {
            colored[i] = -1;
        }
        boolean isBipartite = true;
        for (int i = 0; i < n; i++) {
            if (colored[i] == -1) {
                if (dfs(graph, colored, i, 1) == false) {
                    isBipartite = false;
                    break;
                }
            }
        }

        System.out.println("Is Bipartite:" + isBipartite);
    }

    public static boolean dfs(int[][] graph, int[] colored, int node, int color) {
        // Color the current node
        colored[node] = color;

        // Traverse all neighbors
        for (int neighbor : graph[node]) {
            // If the neighbor is not colored, recursively color it with the opposite color
            if (colored[neighbor] == -1) {
                if (!dfs(graph, colored, neighbor, 1 - color)) {
                    return false; // If any recursive call fails, the graph is not bipartite
                }
            } // If the neighbor is already colored with the same color, it's not bipartite
            else if (colored[neighbor] == colored[node]) {
                return false;
            }
        }

        // All neighbors checked successfully
        return true;
    }

}
