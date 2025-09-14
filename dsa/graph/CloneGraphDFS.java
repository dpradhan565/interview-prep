import java.util.*;
// Definition for a Node.
class Node {
    public int val;
    public List<Node> neighbors;

    // Default constructor
    public Node() {
        val = 0;
        neighbors = new ArrayList<Node>();
    }

    // Constructor with value
    public Node(int _val) {
        val = _val;
        neighbors = new ArrayList<Node>();
    }

    // Constructor with value and neighbors
    public Node(int _val, ArrayList<Node> _neighbors) {
        val = _val;
        neighbors = _neighbors;
    }
}

class CloneGraphDFS {
    // Map to keep track of visited nodes and their corresponding clones
    Map<Node, Node> visited = new HashMap<>();

    public Node cloneGraph(Node node) {
        // Base case: if the input node is null, return null
        if (node == null) return null;

        // If the node has already been visited, return its clone from the map
        if (visited.containsKey(node)) {
            return visited.get(node);
        }

        // Create a new node (clone) with the same value as the original node
        Node clone = new Node(node.val);

        // Store the clone in the visited map before processing neighbors
        visited.put(node, clone);

        // Recursively clone all the neighbors
        for (Node neighbor : node.neighbors) {
            clone.neighbors.add(cloneGraph(neighbor));
        }

        // Return the clone of the original node
        return clone;
    }
}
