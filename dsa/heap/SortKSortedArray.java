import java.util.PriorityQueue;

class SortKSortedArray {

    /*
    ### Problem Statement:
    Given an array of n elements, where each element is at most k positions away from its target position, you need to sort the array efficiently. This type of array is known as a k-sorted array. Your task is to write a function that sorts such an array.

    ### Intuition:
    To sort a k-sorted array, we can leverage a min-heap (priority queue). The idea is to maintain a min-heap of size k+1. By doing so, we ensure that the smallest element within the current window of k+1 elements is always at the root of the heap. This allows us to place the smallest element in its correct position in the array.

    Here's the step-by-step approach:
    1. Initialize a min-heap.
    2. Iterate through the array and add each element to the min-heap.
    3. If the size of the min-heap exceeds k, remove the smallest element from the heap and place it in the correct position in the array.
    4. After processing all elements, place the remaining elements from the heap into the array.

    This approach ensures that each element is placed in its correct position with a time complexity of O(n log k), where n is the number of elements in the array.
    */
    public static void main(String[] args) {
        int[] arr = new int[]{6, 5, 3, 2, 8, 10, 9}; // Input array
        int k = 3; // The value of k
        sortKSortedArray(arr, k); // Sort the k-sorted array
        System.out.println("Sorted array: " + java.util.Arrays.toString(arr)); // Print the sorted array
    }

    // Method to sort a k-sorted array
    private static void sortKSortedArray(int[] arr, int k) {
        // Min-heap to store the elements
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        
        // Iterate through the array
        for (int i = 0; i < arr.length; i++) {
            minHeap.add(arr[i]); // Add the current element to the heap
            
            // If the heap size exceeds k, remove the smallest element and place it in the correct position
            if (minHeap.size() > k) {
                arr[i - k] = minHeap.poll();
            }
        }
        
        // Place the remaining elements from the heap into the array
        for (int i = arr.length - k; i < arr.length; i++) {
            arr[i] = minHeap.poll();
        }
    }
}
/*
### Explanation:
1. **Imports**: The necessary import for `PriorityQueue` is included.
2. **main Method**:
   - **Input Array**: The input array is defined.
   - **Parameter `k`**: The value of `k` is defined, indicating that the array is k-sorted.
   - **Sort K-Sorted Array**: The `sortKSortedArray` method is called to sort the k-sorted array.
   - **Print Result**: The sorted array is printed using `Arrays.toString()` to display the elements.
3. **sortKSortedArray Method**:
   - **Min-Heap Initialization**: A `PriorityQueue` (min-heap) is initialized to store the elements.
   - **Loop Through Array**: The loop iterates through the array, adding each element to the min-heap.
   - **Maintain Heap Size**: If the heap size exceeds `k`, the smallest element is removed from the heap and placed in the correct position in the array.
   - **Place Remaining Elements**: The remaining elements in the heap are placed into the array.
*/