/**
 * Problem Statement:
 * Given an array of integers and an integer k, find the maximum size of a subarray
 * whose sum is equal to k. If no such subarray exists, return 0.
 * Intuition:
 * The problem can be solved using the sliding window technique. The idea is to maintain
 * a window that slides over the array to find subarrays with the desired sum. We start
 * with an empty window and expand it by adding elements from the array until the sum
 * exceeds k. If the sum exceeds k, we shrink the window from the left until the sum
 * becomes less than or equal to k. If the sum is exactly k, we update the maximum size
 * of the subarray. This approach ensures that we efficiently find the maximum size of
 * the subarray with sum equal to k in linear time.
 */
class MaxSubarrayForSumK {

    // Method to find the maximum size of subarray with sum equal to k
    public static int maxSubarrayForSum(int[] arr, int k) {
        int i = 0, j = 0, maxSubArrSize = 0, sum = 0;

        // Iterate through the array
        while (j < arr.length) {
            sum += arr[j]; // Add the current element to the sum
            
            // If the sum exceeds k, shrink the window from the left
            if (sum > k) {
                while (sum > k) {
                    sum -= arr[i]; // Subtract the element at the start of the window
                    i++; // Move the start of the window to the right
                }
            } else if (sum == k) {
                // If the sum is exactly k, update the maximum subarray size
                maxSubArrSize = Math.max(j - i + 1, maxSubArrSize);
            }
            j++; // Move the end of the window to the right
        }
        return maxSubArrSize; // Return the maximum size of subarray with sum k
    }

    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 2, 1, 5, 6};
        int k = 6;
        int maxsizeSub = maxSubarrayForSum(arr, k);
        System.out.println("Maximum size of subarray for sum " + k + " is: " + maxsizeSub);
    }
}