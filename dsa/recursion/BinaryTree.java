//Find height of a binary tree using recursion
// Class representing a node in the binary tree
class Node {
    int value; // Value of the node
    Node left, right; // Left and right child nodes

    // Constructor to create a new node with a given value
    public Node(int item) {
        value = item;
        left = right = null; // Initialize left and right children as null
    }
}
// Class representing the binary tree
public class BinaryTree {
    Node root; // Root node of the binary tree

    // Method to find the height of the binary tree
    int findHeight(Node node) {
        if (node == null) {
            return 0; // Base case: height of an empty tree is 0
        } else {
            // Compute the height of each subtree recursively: Hypothesis
            int leftHeight = findHeight(node.left);
            int rightHeight = findHeight(node.right);

            // Use the larger one
            return Math.max(leftHeight, rightHeight) + 1; // Induction step: height of the tree is the maximum of the heights of the left and right subtrees plus 1
        }
    }

    // Main method to test the findHeight method
    public static void main(String[] args) {
        BinaryTree tree = new BinaryTree(); // Create a new binary tree
        tree.root = new Node(1); // Set the root node
        tree.root.left = new Node(2); // Set the left child of the root
        tree.root.right = new Node(3); // Set the right child of the root
        tree.root.left.left = new Node(4); // Set the left child of the left child of the root
        tree.root.left.right = new Node(5); // Set the right child of the left child of the root
        // Print the height of the tree
        System.out.println("Height of the tree is: " + tree.findHeight(tree.root));
    }
}
/*
1. **Base Case**: If the node is `null`, the height is `0`.
2. **Hypothesis**: Recursively find the height of the left and right subtrees.
3. **Induction**: The height of the current node is the maximum of the heights of the left and right subtrees plus one.
*/