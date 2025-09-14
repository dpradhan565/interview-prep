import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Map;
import java.util.PriorityQueue;

class KClosest {
    // Problem Statement:
    // Given an array of integers, find the k closest elements to a given integer x.
    // The "closeness" of an element is determined by the absolute difference between the element and x.
    // If there are multiple elements with the same difference, any of them can be included in the result.
    // The result should be an array of k integers.

    // Intuition to Solve:
    // 1. Use a max heap (priority queue) to keep track of the k closest elements.
    // 2. Iterate through the array and calculate the absolute difference between each element and x.
    // 3. Store the difference and the element as a key-value pair in the priority queue.
    // 4. Ensure the size of the priority queue does not exceed k by removing the element with the largest difference when necessary.
    // 5. Extract the elements from the priority queue to get the k closest elements.
    // Method to find k closest elements to x in the array
    public static int[] findKClosest(int[] arr, int k, int x) {
        int size = arr.length;
        
        // PriorityQueue to store Map.Entry with the difference as the key and the element as the value
        PriorityQueue<Map.Entry<Integer, Integer>> maxHeap = new PriorityQueue<>(
            (a, b) -> b.getKey().compareTo(a.getKey()) // Max heap based on the difference
        );
        
        // Iterate through the array to populate the priority queue
        for (int i = 0; i < size; i++) {
            // Create an entry with the absolute difference and the element
            Map.Entry<Integer, Integer> entry = new AbstractMap.SimpleEntry<>(Math.abs(arr[i] - x), arr[i]);
            maxHeap.add(entry);
            
            // Maintain the size of the priority queue to be at most k
            if (maxHeap.size() > k) {
                maxHeap.poll();
            }
        }
        
        // Array to store the k closest elements
        int[] result = new int[k];
        int index = 0;
        
        // Extract elements from the priority queue
        while (!maxHeap.isEmpty()) {
            result[index++] = maxHeap.poll().getValue();
        }
        
        return result;
    }

    public static void main(String[] args) {
        int arr[] = new int[]{5, 6, 7, 8, 9}; // Input array
        int k = 3; // Number of closest elements to find
        int x = 7; // Target value
        int[] result = findKClosest(arr, k, x); // Find k closest elements
        System.out.println("K closest elements to x are: " + Arrays.toString(result)); // Print the result
    }
}
