
/**
 * ContainerWithMostWater
 *
 * Problem Statement:
 * Given an array `arr` where each element represents the height of a vertical line
 * on the x-axis, find two lines that together with the x-axis form a container,
 * such that the container contains the most water. Return the maximum amount of water
 * a container can store.
 *
 * Intuition:
 * - The amount of water a container can store is determined by the shorter of the two lines
 *   and the distance between them (width).
 * - A brute force approach involves checking all possible pairs of lines and calculating
 *   the water they can store.
 * - A more efficient approach uses the two-pointer technique:
 *   - Start with two pointers, one at the beginning and one at the end of the array.
 *   - Calculate the water stored by the container formed by the lines at the two pointers.
 *   - Move the pointer pointing to the shorter line inward, as the height of the container
 *     is limited by the shorter line.
 *   - Repeat until the two pointers meet.
 *
 * Time Complexity:
 * - Brute Force Approach (`mostWaterContainerForce`): O(n^2)
 *   - For each line, we check all other lines to calculate the water stored.
 * - Two Pointers Approach (`mostWaterContainerTwoPointers`): O(n)
 *   - Each pointer is moved at most once, resulting in a linear time complexity.
 *
 * Space Complexity:
 * - Both approaches use O(1) additional space.
 *
 * Methods:
 * - `mostWaterContainerForce(int[] arr)`: Implements the brute force approach.
 * - `mostWaterContainerTwoPointers(int[] arr)`: Implements the two-pointer approach.
 */
class ContainerWithMostWater {

    public static void main(String args[]) {
        // Input array representing heights of vertical lines
        int[] arr = {1, 8, 6, 2, 5, 4, 8, 3, 7};

        // Calculate the maximum water using the brute force approach
        int resultBruteForce = mostWaterContainerForce(arr);
        System.out.println("Container with Most Water: " + resultBruteForce); // Output: 49

        // Calculate the maximum water using the two-pointer approach
        int resultTwoPointers = mostWaterContainerTwoPointers(arr);
        System.out.println("Container with Most Water using Two Pointers: " + resultTwoPointers); // Output: 49
    }

    /**
     * Brute force approach to find the maximum water a container can store.
     *
     * @param arr Array of heights
     * @return Maximum water that can be stored
     */
    public static int mostWaterContainerForce(int[] arr) {
        int n = arr.length;
        int maxWater = 0;

        // Edge case: If the array is empty, return 0
        if (n == 0) {
            return maxWater;
        }

        // Iterate through all pairs of lines
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                // Calculate the width between the two lines
                int width = j - i;

                // Calculate the height of the container (minimum of the two lines)
                int height = Integer.min(arr[i], arr[j]);

                // Calculate the water stored by the container
                int water = width * height;

                // Update the maximum water if the current container stores more water
                maxWater = Integer.max(maxWater, water);
            }
        }
        return maxWater;
    }

    /**
     * Two-pointer approach to find the maximum water a container can store.
     *
     * @param arr Array of heights
     * @return Maximum water that can be stored Why Move the Shorter Pointer?
     * Maximizing Area: To maximize the area, you need to consider both width
     * and height. Since the width decreases as the pointers move inward, you
     * need to find a way to potentially increase the height. Shorter Line: The
     * height is limited by the shorter of the two lines. Therefore, moving the
     * pointer pointing to the shorter line inward gives you a chance to find a
     * taller line, which could increase the height and potentially result in a
     * larger area. Inward Movement: By moving the shorter pointer inward, you
     * are effectively exploring all possible combinations of lines to find the
     * maximum area.
     */
    public static int mostWaterContainerTwoPointers(int[] arr) {
        int n = arr.length;
        int maxWater = 0;

        // Initialize two pointers: one at the beginning and one at the end
        int left = 0;
        int right = n - 1;

        // Move the pointers inward until they meet
        while (left < right) {
            // Calculate the width between the two lines
            int width = right - left;

            // Calculate the height of the container (minimum of the two lines)
            int height = Integer.min(arr[left], arr[right]);

            // Calculate the water stored by the container
            int water = width * height;

            // Update the maximum water if the current container stores more water
            maxWater = Integer.max(maxWater, water);

            // Move the pointer pointing to the shorter line inward
            // This is because the height of the container is limited by the shorter line
            // and we want to find a potentially taller line to maximize the area
            if (arr[left] < arr[right]) {
                left++;
            } else {
                right--;
            }
        }
        return maxWater;
    }
}
