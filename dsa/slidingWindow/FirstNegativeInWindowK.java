import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

class FirstNegativesInWindowK {

    /**
     * Problem Statement:
     * Given an array of integers and a number k, find the first negative integer 
     * for each and every window (subarray) of size k. If a window does not contain 
     * a negative integer, then print 0 for that window.
     * 
     * Intuition to Solve:
     * 1. Use a sliding window approach to traverse the array.
     * 2. Maintain a queue to store the negative integers in the current window.
     * 3. For each element in the array, if it is negative, add it to the queue.
     * 4. When the window size reaches k, check the front of the queue:
     *    - If the queue is not empty, the front of the queue is the first negative integer in the window.
     *    - If the queue is empty, there is no negative integer in the window, so add 0 to the result.
     * 5. Slide the window by moving the start and end pointers.
     * 6. If the element going out of the window is the same as the front of the queue, remove it from the queue.
     * 7. Continue this process until the end of the array is reached.
     */
    public static List<Integer> findFirstNegativeBruteForce(int[] arr, int k) {
        int n = arr.length; // Get the length of the array
        List<Integer> list = new ArrayList<>(); // Initialize a list to store the results

        // Iterate through the array to consider each window of size k
        for (int i = 0; i < n - k + 1; i++) {
            // Iterate through the current window
            for (int j = i; j < i + k; j++) {
                // If a negative number is found, add it to the result list and break
                if (arr[j] < 0) {
                    list.add(arr[j]);
                    break;
                }
            }
        }
        return list; // Return the list of first negative numbers for each window
    }

    // Method to find the first negative number in each subarray of size k
    public static List<Integer> firstNegative(int[] arr, int k) {
        int i = 0, j = 0;
        List<Integer> list = new ArrayList<>();
        Queue<Integer> queue = new LinkedList<>();

        // Iterate through the array
        while (j < arr.length) {
            // If the current element is negative, add it to the queue
            if (arr[j] < 0) {
                queue.add(arr[j]);
            }

            // If the window size is less than k, move the end pointer
            if (j - i + 1 < k) {
                j++;
            }
            // When the window size is exactly k
            else if (j - i + 1 == k) {
                // If the queue is not empty, add the first negative number to the list
                if (!queue.isEmpty()) {
                    list.add(queue.peek());
                    // If the first element in the queue is the element going out of the window, remove it from the queue
                    if (queue.peek() == arr[i]) {
                       queue.poll();
                    } 
                } else {
                    // If there is no negative number in the current window, add 0 to the list
                    list.add(0);
                }
                // Move the window
                i++;
                j++;
            }
        }
        return list;
    }

    public static void main(String[] args) {
        int[] arr = {2, -3, 4, -1, -2, 1, 5, -3};
        int k = 3;
        List<Integer> resultBruteForce = findFirstNegativeBruteForce(arr, k);
        System.out.println("First negative in subarray of size " + k + " brute force is: " + resultBruteForce);
        List<Integer> result = firstNegative(arr, k);
        System.out.println("First negative in subarray of size " + k + " is: " + result);
    }
}