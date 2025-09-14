/**
 * Problem Statement:
 * Given an integer array `arr`, find the contiguous subarray (containing at least one number)
 * which has the largest sum and return its sum. A subarray is a contiguous part of an array.
 *
 * Example:
 * Input: arr = [-2, 1, -3, 4, -1, 2, 1, -5, 4]
 * Output: 6
 * Explanation: The subarray [4, -1, 2, 1] has the largest sum = 6.
 *
 * Intuition:
 * The problem can be solved using Kadane's Algorithm. The idea is to iterate through the array
 * while maintaining two variables:
 * 1. `currentSubSum`: Tracks the sum of the current subarray. If it becomes negative,
 *    it is reset to the current element since a negative sum would reduce the overall sum.
 * 2. `maxSubSum`: Tracks the maximum sum encountered so far.
 * By iterating through the array and updating these variables, we can efficiently find the
 * maximum subarray sum.
 *
 * Time Complexity:
 * O(n) - We traverse the array once, performing constant-time operations for each element.
 */
class MaximumSubarraySum {

    public static void main(String[] args) {
        // Input array
        int[] arr = {-2, 1, -3, 4, -1, 2, 1, -5, 4};

        // Calculate maximum subarray sum using brute force approach
        int maxSum = maxSubArraySumBruteForce(arr); // Output: 6
        System.out.println("Maximum Subarray Sum: " + maxSum);

        // Calculate maximum subarray sum using Kadane's algorithm (optimal approach)
        int maxSumOptimal = maxSubArrayOptimal(arr); // Output: 6
        System.out.println("Maximum Subarray Sum (Optimal): " + maxSumOptimal);
    }

    /**
     * Brute force approach to find the maximum subarray sum.
     * This method calculates the sum of all possible subarrays and keeps track of the maximum sum.
     * 
     * Time Complexity: O(n^2) - Nested loops to calculate all subarray sums.
     * Space Complexity: O(1) - No additional space used.
     *
     * @param arr Input array
     * @return Maximum subarray sum
     */
    public static int maxSubArraySumBruteForce(int[] arr) {
        int maxSubArrSum = Integer.MIN_VALUE; // Initialize max sum to the smallest possible value

        // Outer loop to fix the starting point of the subarray
        for (int i = 0; i < arr.length; i++) {
            int currSubArrSum = 0; // Initialize current subarray sum to 0

            // Inner loop to calculate the sum of subarrays starting at index `i`
            for (int j = i; j < arr.length; j++) {
                currSubArrSum += arr[j]; // Add the current element to the subarray sum
                maxSubArrSum = Math.max(maxSubArrSum, currSubArrSum); // Update max sum if needed
            }
        }
        return maxSubArrSum; // Return the maximum subarray sum
    }

    /**
     * Optimal approach to find the maximum subarray sum using Kadane's Algorithm.
     * This method efficiently calculates the maximum subarray sum in a single pass.
     * 
     * Time Complexity: O(n) - Single traversal of the array.
     * Space Complexity: O(1) - No additional space used.
     *
     * @param arr Input array
     * @return Maximum subarray sum
     */
    public static int maxSubArrayOptimal(int[] arr) {
        int maxSubSum = arr[0]; // Initialize max sum to the first element
        int currentSubSum = arr[0]; // Initialize current subarray sum to the first element

        // Iterate through the array starting from the second element
        for (int i = 1; i < arr.length; i++) {
            // If the current subarray sum is negative, reset it to the current element
            if (currentSubSum < 0) {
                currentSubSum = arr[i];
            } else {
                // Otherwise, add the current element to the subarray sum
                currentSubSum += arr[i];
            }

            // Update the maximum subarray sum if the current subarray sum is greater
            maxSubSum = Math.max(maxSubSum, currentSubSum);
        }
        return maxSubSum; // Return the maximum subarray sum
    }
}
