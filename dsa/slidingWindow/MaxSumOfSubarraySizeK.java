class MaxSumOfSubarraySizeK {
    // Problem Statement:
    // Given an array of integers and a number k, find the maximum sum of a subarray of size k.

    // Intuition to Solve It:
    // The problem can be solved using the sliding window technique. 
    //The idea is to maintain a window of size k and slide it over the array to find the maximum sum. 
    // Initially, we calculate the sum of the first k elements. Then, for each subsequent element,
    // we slide the window by one position to the right by subtracting the element that is left behind and adding the new element. 
    // This way, we can efficiently find the maximum sum of any subarray of size k in linear time.
    
    // Brute force approach to find the maximum sum of a subarray of size k
    // Time Complexity: O(n*k), where n is the size of the array
    public static int findMaxSumBruteForce(int[] arr, int k) {
        int n = arr.length;
        int maxSum = Integer.MIN_VALUE; // Initialize maxSum to the smallest possible integer value
        
        // Iterate through the array to consider all possible subarrays of size k
        for (int i = 0; i < n - k + 1; i++) {
            int currentWindowSum = 0; // Initialize the sum of the current window
            
            // Calculate the sum of the current window of size k
            for (int j = i; j < i + k; j++) {
                currentWindowSum += arr[j];
            }
            
            // Update maxSum if the current window sum is greater
            maxSum = Integer.max(maxSum, currentWindowSum);
        }
        
        // Return the maximum sum found
        return maxSum;
    }
    
    // Optimized approach using the sliding window technique to find the maximum sum of a subarray of size k
    public static int findMaxSumSubarray(int[] arr, int k) {
        int i = 0, j = 0, sum = 0, maxSum = Integer.MIN_VALUE;
        
        // Traverse the array
        while (j < arr.length) {
            // Add the current element to the sum
            sum = sum + arr[j];
            
            // If the window size is less than k, expand the window
            if (j - i + 1 < k) {
                j++;
            }
            // If the window size is exactly k
            else if (j - i + 1 == k) {
                //1. Update the maximum sum if the current sum is greater
                maxSum = Math.max(sum, maxSum);
                
                //2. Slide the window to the right by subtracting the element at the start of the window
                sum = sum - arr[i];
                
                // Move the start of the window to the right
                i++;
                
                // Move the end of the window to the right
                j++;
            }
        }
        
        return maxSum;
    }

    public static void main(String[] args) {
        int[] arr = {2, -3, 4, -1, -2, 1, 5, -3};
        int k = 3;
        int maxSumBruteForce = findMaxSumBruteForce(arr, k);
        System.out.println("Maximum sum of subarray of size " + k + " brute force is: " + maxSumBruteForce);
        int maxSum = findMaxSumSubarray(arr, k);
        System.out.println("Maximum sum of subarray of size " + k + " is: " + maxSum);

    }
}