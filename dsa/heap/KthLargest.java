import java.util.PriorityQueue;

class KthLargest {

    // Problem Statement:
    // Given an integer array `arr` and an integer `k`, find the k-th largest element in the array.
    // The k-th largest element is the element that would be in the k-th position if the array were sorted in descending order.

    // Intuition to Solve the Problem:
    // To find the k-th largest element efficiently, we can use a min-heap (priority queue) of size `k`.
    // The idea is to maintain a heap of the k largest elements encountered so far while iterating through the array.
    // By the end of the iteration, the root of the heap will be the k-th largest element in the array.
    // This approach ensures that we only keep track of the k largest elements, making it more efficient than sorting the entire array.
    public static void main(String[] args) {
        int[] arr = new int[]{5, 6, 7, 11, 15, 9}; // Input array
        int k = 3; // The k-th largest element to find
        int result = findKthLargest(arr, k); // Find the k-th largest element
        System.out.println("Kth largest element is: " + result); // Print the result
    }

    // Method to find the k-th largest element in the array
    private static int findKthLargest(int[] arr, int k) {
        // Min-heap to store the k largest elements
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        
        // Iterate through the array
        for (int i = 0; i < arr.length; i++) {
            minHeap.add(arr[i]); // Add the current element to the heap
            
            // If the heap size exceeds k, remove the smallest element
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }
        
        // The root of the heap is the k-th largest element
        return minHeap.peek();
    }
}
