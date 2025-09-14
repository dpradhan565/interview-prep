import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Problem Statement:
 * Given an array of integers and an integer k, find the k most frequent elements in the array.
 * The output should be an array of the k most frequent elements sorted by their frequency in descending order.
 * 
 * Intuition:
 * 1. Use a HashMap to count the frequency of each element in the input array.
 * 2. Use a max-heap (PriorityQueue) to store the elements based on their frequency.
 * 3. Extract the elements from the heap to get the k most frequent elements.
 * 
 * Steps:
 * 1. Count the frequency of each element in the input array and store it in a HashMap.
 * 2. Use a max-heap to store the elements by their frequency.
 * 3. Extract the elements from the heap and store them in the result array.
 * 4. Return the result array containing the k most frequent elements.
 */
class FrequencySort {
    public static void main(String[] args) {
        int[] arr = new int[]{1, 2, 1, 2, 1, 3}; // Input array
        int k = 2; // The value of k
        int[] result = frequencySort(arr, k); // Find the k most frequent elements
        System.out.println("Top k frequent elements are: " + java.util.Arrays.toString(result)); // Print the result
    }

    public static int[] frequencySort(int[] nums, int k) {
        // Step 1: Count the frequency of each element and store as value in map
        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1); // Increment the frequency count for each element
        }

        // Step 2: Use a max-heap to store the elements by their frequency
        PriorityQueue<Map.Entry<Integer, Integer>> maxHeap = new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            maxHeap.add(entry); // Add each entry to the min-heap
        }

        // Step 3: Extract the elements from the heap
        int[] result = new int[nums.length];
        int i = 0;
        while (!maxHeap.isEmpty()) {
            Map.Entry<Integer, Integer> entry = maxHeap.poll(); // Get the element with the highest frequency
            int count = entry.getValue(); // Get the frequency of the element
            int value = entry.getKey(); // Get the element value
            while (count > 0) {
                result[i] = value; // Add the element to the result array
                i++;
                count--; // Decrease the count
            }
        }

        return result; // Return the result array
    }
}