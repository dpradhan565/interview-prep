class TrappingRainWater {

    /*
     * Problem:
     * Given an array `arr` where each element represents the height of a bar in a histogram,
     * calculate the amount of water that can be trapped between the bars after raining.

     * Intuition:
     * Water can be trapped at a bar only if there are taller bars on both its left and right sides.
     * The amount of water trapped at a bar is determined by the minimum of the maximum heights
     * to its left and right, minus the height of the bar itself.
     * 
     * Approaches:
     * 1. Brute Force: For each bar, calculate the maximum heights to its left and right, and compute the trapped water.
     * 2. Better Approach (Dynamic Programming): Precompute the maximum heights to the left and right for all bars to avoid redundant calculations.
     * 3. Two Pointer Approach: Use two pointers to calculate the trapped water in a single pass, optimizing space usage.
     */
    public static void main(String args[]) {
        int[] arr = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};

        // Brute Force Approach
        int resultBruteForce = trapBruteForce(arr);
        System.out.println("Trapped Rain Water: " + resultBruteForce);

        // Better Approach (Dynamic Programming)
        int resultBetter = trapRainWaterBetter(arr);
        System.out.println("Trapped Rain Water using better approach: " + resultBetter);

        // Two Pointer Approach
        int resultTwoPointer = trapRainWaterTwoPointer(arr);
        System.out.println("Trapped Rain Water using two pointer approach: " + resultTwoPointer);
    }

    // Two Pointer Approach
    /*Why Move the Smaller Pointer?
If leftMax < rightMax: This means the left boundary is shorter. 
Therefore, the water trapped at the left pointer is determined by leftMax. 
Moving the left pointer to the right allows you to potentially find a taller boundary on the left side, which could trap more water.
If leftMax >= rightMax: This means the right boundary is shorter or equal. 
Therefore, the water trapped at the right pointer is determined by rightMax. 
Moving the right pointer to the left allows you to potentially find a taller boundary on the right side, which could trap more water.
     */
    public static int trapRainWaterTwoPointer(int[] arr) {
        int leftMax = 0; // Maximum height to the left
        int rightMax = 0; // Maximum height to the right
        int left = 0; // Left pointer
        int right = arr.length - 1; // Right pointer
        int water = 0; // Total trapped water

        while (left < right) {
            // Update leftMax and rightMax
            leftMax = Integer.max(arr[left], leftMax);
            rightMax = Integer.max(arr[right], rightMax);

            // Calculate trapped water based on the smaller of the two maximums
            if (leftMax < rightMax) {
                water += (leftMax - arr[left]); // Water trapped at the left pointer
                left++; // Move the left pointer, since it is smaller
            } else {
                water += (rightMax - arr[right]); // Water trapped at the right pointer
                right--; // Move the right pointer, since it is smaller
            }
        }
        return water;
    }

    // Better Approach (Dynamic Programming)
    public static int trapRainWaterBetter(int[] arr) {
        int n = arr.length;
        int[] left = new int[n]; // Array to store maximum heights to the left
        int[] right = new int[n]; // Array to store maximum heights to the right
        left[0] = arr[0]; // Initialize the first element of left array
        right[n - 1] = arr[n - 1]; // Initialize the last element of right array
        int maxRainWater = 0; // Total trapped water

        // Fill the left array with maximum heights to the left
        for (int i = 1; i < n; i++) {
            left[i] = Integer.max(arr[i], left[i - 1]);
        }

        // Fill the right array with maximum heights to the right
        for (int j = n - 2; j >= 0; j--) {
            right[j] = Integer.max(arr[j], right[j + 1]);
        }

        // Calculate the trapped water at each bar
        for (int k = 0; k < n; k++) {
            maxRainWater += Integer.min(left[k], right[k]) - arr[k];
        }
        return maxRainWater;
    }

    // Brute Force Approach
    public static int trapBruteForce(int[] arr) {
        int n = arr.length;
        int maxWater = 0; // Total trapped water

        if (n == 0) {
            return maxWater; // Edge case: empty array
        }
        // Iterate through each bar (excluding the first and last bars)
        for (int i = 1; i < n - 1; i++) {
            int leftMax = 0, rightMax = 0;

            // Find the maximum height to the left of the current bar
            for (int j = 0; j < i; j++) {
                leftMax = Math.max(leftMax, arr[j]);
            }

            // Find the maximum height to the right of the current bar
            for (int j = i + 1; j < n; j++) {
                rightMax = Math.max(rightMax, arr[j]);
            }

            // Calculate the trapped water at the current bar
            int water = Math.min(leftMax, rightMax) - arr[i];
            if (water > 0) {
                maxWater += water; // Add to the total trapped water
            }
        }
        return maxWater;
    }
}
