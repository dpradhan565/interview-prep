
/**
 * Problem Description:
 * Given a 2D matrix where each row is sorted in ascending order, 
 * determine if a target value exists in the matrix. Return true if the target is found, otherwise false.
 *
 * Intuition:
 * Since each row is sorted, we can efficiently search for the target in each row using binary search.
 * Iterate through each row and apply binary search to check if the target exists.
 * If found in any row, return true; otherwise, return false after checking all rows.
 *
 * Code:
 * - The `searchMatrix` method iterates through each row of the matrix and calls `binarySearch` on that row.
 * - The `binarySearch` method performs a standard binary search on a sorted array.
 *
 * Time Complexity:
 * - Let n be the number of rows and m be the number of columns.
 * - For each row, binary search takes O(log m) time.
 * - Total time complexity: O(n * log m)
 */
class SearchInMatrix {

    public boolean searchMatrix(int[][] matrix, int target) {
        int n = matrix.length;
        for (int i = 0; i < n; i++) {
            if (binarySearch(matrix[i], target)) {
                return true;
            }
        }
        return false;

    }

    public boolean binarySearch(int[] arr, int target) {
        int low = 0;
        int high = arr.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] == target) {
                return true;
            } else if (arr[mid] > target) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }

        }
        return false;

    }
}
