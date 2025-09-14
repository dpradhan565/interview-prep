public class BSFindFirstOccurenceOfOne {
    // Find the first occurrence of one in an infinite 0 and 1 array
    // Problem Statement:
    // Given an infinite binary array (an array with 0s followed by 1s), find the index of the first occurrence of 1.
    // The array is infinite, so you cannot use the length of the array to determine the search range.
    // You need to find an efficient way to locate the first occurrence of 1.

    // Intuition to Solve:
    // 1. Since the array is infinite, we cannot use the array length to determine the search range.
    // 2. Start with a small range and expand it exponentially until we find a 1 or reach the end of the array.
    // 3. Once we have a range where 1 is present, perform a binary search within that range to find the first occurrence of 1.
    // 4. The binary search will help us efficiently locate the first occurrence by repeatedly dividing the search range in half.
    public static int findFirstOccurrenceOfOne(int[] arr) {
        int start = 0;
        int end = 1;
        int res = -1;

        // Expand the search range exponentially until we find a 1 or reach the array's end
        while (end < arr.length && arr[end] < 1) {
            start = end;
            end = 2 * end;
        }

        // Perform binary search within the identified range
        while (start <= end && end < arr.length) {
            int mid = start + (end - start) / 2;

            // If mid element is 1, update result and search in the left half to find first occurrence
            if (arr[mid] == 1) {
                res = mid;
                end = mid - 1;
            } 
            // If mid element is less than 1, search in the right half
            else if (arr[mid] < 1) {
                start = mid + 1;
            } 
            // If mid element is greater than 1, search in the left half
            else {
                end = mid - 1;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] arr = new int[]{0, 0, 0, 0, 0, 1, 1, 1, 1, 1}; // Initialize the array
        int index = findFirstOccurrenceOfOne(arr); // Call the binary search method
        System.out.println("First occurrence of 1 found at index " + index); // Print the result
    }
}
