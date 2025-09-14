import java.util.PriorityQueue;

/**
 * Problem Statement:
 * Given an array of integers, find the sum of all elements that lie between the k1-th smallest element 
 * and the k2-th smallest element in the array. The k1-th and k2-th smallest elements themselves are not included 
 * in the sum.
 *
 * Intuition:
 * 1. First, find the k1-th smallest element in the array.
 * 2. Then, find the k2-th smallest element in the array.
 * 3. Iterate through the array and sum up all elements that are greater than the k1-th smallest element 
 *    and less than the k2-th smallest element.
 * 4. Return the computed sum.
 *
 * The k-th smallest element can be efficiently found using a max-heap (priority queue) where we maintain 
 * the k smallest elements seen so far. By the end of the iteration, the root of the heap will be the k-th 
 * smallest element.
 */
public class SumOfElementsBetweenK1AndK2 {

    public static void main(String[] args) {
        int[] arr = new int[]{5, 6, 7, 11, 15, 9}; // Input array
        int k1 = 3; // The k1-th smallest element to find
        int k2 = 5; // The k2-th smallest element to find
        int first = findKthSmallest(arr, k1); // Find the k1-th smallest element
        int second = findKthSmallest(arr, k2); // Find the k2-th smallest element
        int result = 0; // Initialize result to store the sum of elements between k1 and k2
        for (int i = 0; i < arr.length; i++) { // Iterate through the array
            if (arr[i] > first && arr[i] < second) { // Check if the element is between k1-th and k2-th smallest elements
                result += arr[i]; // Add the element to the result
            }
        }
        System.out.println("Sum of elements between k1 and k2 is: " + result); // Print the result
    }

    private static int findKthSmallest(int[] arr, int k) {
        PriorityQueue<Integer> queue = new PriorityQueue<>((a, b) -> b - a); // Max-heap to store the k smallest elements
        for (int i : arr) { // Iterate through the array
            queue.add(i); // Add each element to the heap
        }
        while (queue.size() > k) { // Maintain the size of the heap to be k
            queue.poll(); // Remove the largest element in the heap
        }
        return queue.peek(); // The root of the heap is the k-th smallest element
    }
}
