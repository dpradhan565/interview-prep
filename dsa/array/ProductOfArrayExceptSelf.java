/**
 * Problem Statement:
 * Given an integer array `arr`, return an array `result` such that `result[i]` is equal to the
 * product of all the elements of `arr` except `arr[i]`. The solution must be implemented without
 * using division and should run in O(n) time complexity.
 *
 * Intuition:
 * The problem can be solved by calculating the product of all elements to the left of each index
 * and the product of all elements to the right of each index. By multiplying these two products
 * for each index, we can determine the desired result. This can be achieved in two passes:
 * 1. In the first pass, calculate the prefix product for each index and store it in the result array.
 * 2. In the second pass, calculate the postfix product for each index while updating the result array.
 *
 * Time Complexity:
 * The solution runs in O(n) time, where n is the length of the input array. This is because we
 * traverse the array twice (once for prefix products and once for postfix products).
 *
 * Space Complexity:
 * The solution uses O(1) additional space (excluding the output array), as the calculations are
 * performed in-place using the result array.
 */
class ProductOfArrayExceptSelf {

    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4};

        // Brute force approach
        int[] resultBruteForce = productExceptSelfBruteForce(arr);
        // Output: [24, 12, 8, 6]
        for (int num : resultBruteForce) {
            System.out.print(num + " ");
        }
        System.out.println();

        // Better approach using prefix and postfix arrays
        int[] resultBetter = productExceptSelfBetter(arr);
        // Output: [24, 12, 8, 6]
        for (int num : resultBetter) {
            System.out.print(num + " ");
        }
        System.out.println();

        // Optimal approach with O(1) space
        int[] resultOptimal = productExceptSelf(arr);
        // Output: [24, 12, 8, 6]
        for (int num : resultOptimal) {
            System.out.print(num + " ");
        }
        System.out.println();
    }

    /**
     * Brute force approach to calculate the product of all elements except the current index.
     * Time Complexity: O(n^2)
     * Space Complexity: O(n)
     *
     * @param arr The input array.
     * @return The resulting array with products.
     */
    public static int[] productExceptSelfBruteForce(int[] arr) {
        int[] prodArr = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            int prod = 1;
            // Multiply all elements except the current index
            for (int j = 0; j < arr.length; j++) {
                if (i != j) {
                    prod *= arr[j];
                }
            }
            prodArr[i] = prod;
        }
        return prodArr;
    }

    /**
     * Better approach using prefix and postfix arrays.
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param arr The input array.
     * @return The resulting array with products.
     */
    public static int[] productExceptSelfBetter(int[] arr) {
        int[] prodArr = new int[arr.length];
        int[] prefixProdArr = new int[arr.length];
        int[] postfixProdArr = new int[arr.length];

        // Calculate prefix products
        prefixProdArr[0] = 1; // No elements to the left of the first element
        for (int i = 1; i < arr.length; i++) {
            prefixProdArr[i] = prefixProdArr[i - 1] * arr[i - 1];
        }

        // Calculate postfix products
        postfixProdArr[arr.length - 1] = 1; // No elements to the right of the last element
        for (int j = arr.length - 2; j >= 0; j--) {
            postfixProdArr[j] = postfixProdArr[j + 1] * arr[j + 1];
        }

        // Combine prefix and postfix products
        for (int k = 0; k < arr.length; k++) {
            prodArr[k] = prefixProdArr[k] * postfixProdArr[k];
        }
        return prodArr;
    }

    /**
     * Optimal approach to calculate the product of all elements except the current index.
     * Time Complexity: O(n)
     * Space Complexity: O(1) (excluding the output array)
     *
     * @param arr The input array.
     * @return The resulting array with products.
     */
    public static int[] productExceptSelf(int[] arr) {
        int[] result = new int[arr.length];

        // First pass: Calculate prefix products and store in result array
        int pre = 1; // Prefix product
        for (int i = 0; i < arr.length; i++) {
            result[i] = pre; // Store the prefix product
            pre *= arr[i];   // Update the prefix product
        }

        // Second pass: Calculate postfix products and update result array
        int post = 1; // Postfix product
        for (int i = arr.length - 1; i >= 0; i--) {
            result[i] *= post; // Multiply with the postfix product
            post *= arr[i];    // Update the postfix product
        }

        return result;
    }
}
