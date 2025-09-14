import java.util.Stack;

/**
 * The MaxRectangleOfBinary class provides a solution to find the maximum area
 * of a rectangle formed by 1s in a binary matrix. The solution leverages the
 * concept of histograms and stack-based techniques to efficiently compute the
 * maximum area.
 *
 * Intuition:
 * - The problem is reduced to finding the largest rectangle in a histogram for
 *   each row of the binary matrix.
 * - Each row is treated as the base of a histogram, where the height of each
 *   bar is determined by the number of consecutive 1s above it (including the
 *   current row).
 * - The algorithm uses two helper functions, NSL (Nearest Smaller to Left) and
 *   NSR (Nearest Smaller to Right), to calculate the width of the rectangle
 *   for each bar in the histogram.
 * - The maximum area is computed for each row's histogram and updated
 *   iteratively.
 *
 * Key Steps:
 * 1. Initialize a temporary array to store the histogram heights for the first
 *    row.
 * 2. Compute the maximum area for the first row's histogram.
 * 3. For each subsequent row:
 *    - Update the histogram heights based on the binary matrix values.
 *    - Compute the maximum area for the updated histogram.
 * 4. Return the maximum area found across all rows.
 *
 * Helper Functions:
 * - `findMaxAreaInHistogram`: Computes the maximum area of a rectangle in a
 *   histogram using NSL and NSR.
 * - `NSL`: Finds the nearest smaller element to the left for each element in
 *   the histogram.
 * - `NSR`: Finds the nearest smaller element to the right for each element in
 *   the histogram.
 *
 * Time Complexity:
 * - O(rows * cols): Each row is processed once, and finding the maximum area
 *   in a histogram takes O(cols).
 *
 * Space Complexity:
 * - O(cols): Temporary arrays for histogram heights, NSL, and NSR.
 */
public class MaxRectangleOfBinary {
    public static void main(String[] args) {
        int[][] arr = {
                {0, 1, 1, 0},
                {1, 1, 1, 1},
                {0, 1, 1, 0},
                {1, 1, 0, 0}
        };

        // Output the maximum area of a rectangle in the binary matrix
        System.out.println(maxAreaRectangleInBinaryMatrix(arr)); // Output: 6
    }

    // Function to find the maximum area rectangle in a binary matrix
    public static int maxAreaRectangleInBinaryMatrix(int[][] arr) {
        int row = arr.length;
        int col = arr[0].length;
        int[] tempArr = new int[col];

        // Initialize the tempArr with the first row of the matrix
        for (int i = 0; i < col; i++) {
            tempArr[i] = arr[0][i];
        }

        // Find the maximum area for the first row
        int maxArea = findMaxAreaInHistogram(tempArr);

        // Iterate through the remaining rows
        for (int j = 1; j < row; j++) {
            for (int k = 0; k < col; k++) {
                // Update tempArr: if the current cell is 0, reset to 0; otherwise, add the value
                if (arr[j][k] == 0) {
                    tempArr[k] = 0;
                } else {
                    tempArr[k] += arr[j][k];
                }
            }
            // Calculate the maximum area for the updated histogram
            maxArea = Math.max(findMaxAreaInHistogram(tempArr), maxArea);
        }

        return maxArea;
    }

    // Function to find the maximum area in a histogram
    public static int findMaxAreaInHistogram(int[] arr) {
        int max = Integer.MIN_VALUE;

        // Find the nearest smaller elements to the left and right
        int[] left = NSL(arr);
        int[] right = NSR(arr);

        // Calculate the maximum area for each bar in the histogram
        for (int i = 0; i < arr.length; i++) {
            int width = right[i] - left[i] - 1; // Width of the rectangle
            max = Math.max(arr[i] * width, max); // Update the maximum area
        }

        return max;
    }

    // Function to find the nearest smaller element to the left for each element
    public static int[] NSL(int[] arr) {
        int[] left = new int[arr.length];
        Stack<Integer> stack = new Stack<>();

        for (int i = 0; i < arr.length; i++) {
            // Pop elements from the stack until a smaller element is found
            while (!stack.isEmpty() && arr[stack.peek()] >= arr[i]) {
                stack.pop();
            }
            // If the stack is empty, no smaller element exists; otherwise, use the top of the stack
            left[i] = stack.isEmpty() ? -1 : stack.peek();
            stack.push(i); // Push the current index onto the stack
        }

        return left;
    }

    // Function to find the nearest smaller element to the right for each element
    public static int[] NSR(int[] arr) {
        int[] right = new int[arr.length];
        Stack<Integer> stack = new Stack<>();

        for (int i = arr.length - 1; i >= 0; i--) {
            // Pop elements from the stack until a smaller element is found
            while (!stack.isEmpty() && arr[stack.peek()] >= arr[i]) {
                stack.pop();
            }
            // If the stack is empty, no smaller element exists; otherwise, use the top of the stack
            right[i] = stack.isEmpty() ? arr.length : stack.peek();
            stack.push(i); // Push the current index onto the stack
        }

        return right;
    }
}
