
import java.util.Arrays;
import java.util.PriorityQueue;

class KLargestElements {

    /*
    Problem Statement:
    Given an array of integers and an integer k, find the k largest elements in the array. The output should be an array containing these k largest elements in any order.

    Intuition to Solve:
    To solve this problem, we can use a min-heap (priority queue) to keep track of the k largest elements encountered so far. The idea is to iterate through the array and maintain a heap of size k. For each element in the array, we add it to the heap. If the heap size exceeds k, we remove the smallest element from the heap. This ensures that the heap always contains the k largest elements. Finally, we convert the heap to an array and return it as the result.
    */
    public static void main(String[] args) {
        int[] arr = new int[]{5, 6, 7, 11, 15, 9}; // Input array
        int k = 3; // The k largest elements to find
        Integer[] result = findKLargestElements(arr, k); // Find the k largest elements
        System.out.println("K largest elements are: " + Arrays.toString(result)); // Print the result
    }

    // Method to find the k largest elements in the array
    private static Integer[] findKLargestElements(int[] arr, int k) {
        // Min-heap to store the k largest elements
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        // Iterate through the array
        for (int i = 0; i < arr.length; i++) {
            minHeap.add(arr[i]); // Add the current element to the heap

            // If the heap size exceeds k, remove the smallest element present in the top
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        // Convert the min-heap to an array
        return minHeap.toArray(new Integer[0]);

    }
}
