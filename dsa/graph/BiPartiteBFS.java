import java.util.LinkedList;
import java.util.Queue;

class BiPartiteBFS {

    public static void main(String[] args) {

        int[][] graph = {
            {1, 2}, // Node 0 is connected to nodes 1 and 2
            {0, 3}, // Node 1 is connected to nodes 0 and 3
            {0}, // Node 2 is connected to node 0
            {1} // Node 3 is connected to node 1
        };

        int n = graph.length;
        int[] colored = new int[n];
        for (int i = 0; i < n; i++) {
            colored[i] = -1;
        }
        boolean isBipartite = true;
        for (int i = 0; i < n; i++) {
            if (colored[i] == -1) {
                colored[i] = 0; // Start coloring with color 0
                // Perform BFS to color the graph
                if (bfs(graph, colored, i) == false) {
                    isBipartite = false;
                    break;
                }
            }
        }

        System.out.println("Is Bipartite:" + isBipartite);
    }

    public static boolean bfs(int[][] graph, int[] colored, int i) {
        Queue<Integer> queue = new LinkedList();
        queue.add(i);
        while (!queue.isEmpty()) {
            int currentNode = queue.poll();
            for (int neighborNode : graph[currentNode]) {
                if (colored[neighborNode] == -1) {
                    colored[neighborNode] = 1 - colored[currentNode]; // Alternate color
                    // Add the neighbor node to the queue for further processing
                    queue.add(neighborNode);
                } else if (colored[neighborNode] == colored[currentNode]) {
                    return false;
                }
            }
        }
        return true;
    }

}
