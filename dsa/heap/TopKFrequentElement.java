import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

class TopKFrequentElement {
    // Problem Statement:
    // Given an integer array `nums` and an integer `k`, return the `k` most frequent elements. 
    // You may return the answer in any order.

    // Intuition to Solve the Problem:
    // 1. First, we need to count the frequency of each element in the array. This can be done using a HashMap where the key is the element and the value is its frequency.
    // 2. Once we have the frequencies, we need a way to keep track of the top `k` elements with the highest frequencies. A min-heap (priority queue) can be used for this purpose. 
    //    The heap will store the elements based on their frequencies, with the smallest frequency at the top.
    // 3. We iterate through the frequency map and add each entry to the heap. If the size of the heap exceeds `k`, we remove the smallest element (the root of the heap).
    // 4. Finally, we extract the elements from the heap, which will be the `k` most frequent elements.
    public static void main(String[] args) {
        int[] arr = new int[]{1, 1, 1, 2, 2, 3}; // Input array
        int k = 2; // The value of k
        int[] result = topKFrequent(arr, k); // Find the k most frequent elements
        System.out.println("Top k frequent elements are: " + java.util.Arrays.toString(result)); // Print the result
    }

    public static int[] topKFrequent(int[] nums, int k) {
        // Step 1: Count the frequency of each element
        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        // Step 2: Use a min-heap to keep track of the top k elements
        PriorityQueue<Map.Entry<Integer, Integer>> minHeap = new PriorityQueue<>((a, b) -> a.getValue() - b.getValue());
        //Comparator: The lambda expression (a, b) -> a.getValue() - b.getValue() defines the order of the elements in the priority queue. 
        //It ensures that the entry with the smallest value (frequency) is at the front of the queue.
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            minHeap.add(entry);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        // Step 3: Extract the elements from the heap
        int[] result = new int[k];
        for (int i = 0; i < k; i++) {
            result[i] = minHeap.poll().getKey();
        }

        return result;
    }
}
