import java.util.*;
// Definition for a Node.
class Node {
    public int val;
    public List<Node> neighbors;

    public Node() {
        val = 0;
        neighbors = new ArrayList<Node>();
    }

    public Node(int _val) {
        val = _val;
        neighbors = new ArrayList<Node>();
    }

    public Node(int _val, ArrayList<Node> _neighbors) {
        val = _val;
        neighbors = _neighbors;
    }
}


class CloneGraph {
    public Node cloneGraph(Node node) {
        // If the input node is null, return null
        if (node == null) return null;

        // Map to keep track of visited nodes and their clones
        Map<Node, Node> visited = new HashMap<>();

        // Queue for BFS traversal
        Queue<Node> queue = new LinkedList<>();

        // Clone the root node and add it to the visited map
        Node clone = new Node(node.val);
        visited.put(node, clone);

        // Start BFS traversal from the root node
        queue.add(node);

        while (!queue.isEmpty()) {
            // Get the current node from the queue
            Node current = queue.poll();

            // Iterate through all neighbors of the current node
            for (Node neighbor : current.neighbors) {
                // If the neighbor hasn't been visited (cloned) yet
                if (!visited.containsKey(neighbor)) {
                    // Clone the neighbor and add it to the visited map
                    visited.put(neighbor, new Node(neighbor.val));
                    // Add the original neighbor to the queue for further traversal
                    queue.add(neighbor);
                }

                // Add the cloned neighbor to the neighbors list of the cloned current node
                visited.get(current).neighbors.add(visited.get(neighbor));
            }
        }

        // Return the clone of the original input node
        return clone;
    }
}
