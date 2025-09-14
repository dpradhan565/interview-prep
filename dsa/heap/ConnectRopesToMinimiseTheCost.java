import java.util.PriorityQueue;

/**
 * Problem Statement:
 * Given an array of integers representing the lengths of ropes, the task is to connect all the ropes into one rope.
 * The cost to connect two ropes is equal to the sum of their lengths. The goal is to minimize the total cost to connect all the ropes.
 *
 * Intuition:
 * To minimize the total cost of connecting the ropes, we should always connect the two smallest ropes first.
 * This is because connecting smaller ropes first will result in smaller intermediate costs, which will help in minimizing the overall cost.
 * A priority queue (min-heap) can be used to efficiently retrieve and remove the smallest ropes.
 * The algorithm involves repeatedly removing the two smallest ropes from the priority queue, calculating the cost to connect them,
 * adding this cost to the total cost, and then adding the new rope (resulting from the connection) back to the priority queue.
 * This process continues until only one rope is left in the priority queue, and the total cost accumulated is the minimum cost to connect all ropes.
 */
public class ConnectRopesToMinimiseTheCost {

    // Function to calculate the minimum cost to connect all ropes
    public static int minCost(int[] ropes) {
        // Create a priority queue to store the lengths of the ropes
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        
        // Add all ropes to the priority queue
        for (int rope : ropes) {
            pq.add(rope);
        }

        int totalCost = 0;
        
        // Continue connecting ropes until only one rope is left
        while (pq.size() > 1) {
            // Remove the two smallest ropes from the queue
            int first = pq.poll();
            int second = pq.poll();
            
            // Calculate the cost to connect these two ropes
            int cost = first + second;
            
            // Add this cost to the total cost
            totalCost += cost;
            
            // Add the new rope back to the priority queue
            pq.add(cost);
        }

        // Return the total cost to connect all ropes
        return totalCost;
    }

    public static void main(String[] args) {
        // Example array of rope lengths
        int[] ropes = {4, 3, 2, 6};
        
        // Print the minimum cost to connect all ropes
        System.out.println("Minimum cost to connect ropes: " + minCost(ropes));
    }
}