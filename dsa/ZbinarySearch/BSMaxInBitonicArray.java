
public class BSMaxInBitonicArray {

    // Problem Statement:
    // Given a bitonic array, which is an array that is first monotonically increasing and then monotonically decreasing,
    // find the maximum element in the array. The array does not contain any duplicate elements.

    // Intuition to solve it:
    // The problem can be solved using a modified binary search approach. In a bitonic array, there is a peak element
    // which is greater than its neighbors. We can use binary search to find this peak element efficiently.
    // - If the middle element is greater than both its neighbors, it is the peak element.
    // - If the middle element is greater than its left neighbor but smaller than its right neighbor, the peak lies on the right side.
    // - If the middle element is smaller than its left neighbor but greater than its right neighbor, the peak lies on the left side.
    // - If the middle element is the first or last element, handle these edge cases separately.
    public static void main(String[] args) {
        int[] arr = new int[]{1, 2, 3, 4, 3, 2}; // Initialize the array
        int peakElement = findPeakElement(arr); // Call the binary search method
        System.out.println("Peak element is " + peakElement); // Print the result
    }

    private static int findPeakElement(int[] arr) {
        int start = 0;
        int end = arr.length - 1;

        while (start <= end) {
            int mid = start + (end - start) / 2; //  mid calculation

            // Check if mid is a peak element
            if (mid > 0 && mid < arr.length - 1) {
                if (arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]) {
                    return arr[mid];
                } else if (arr[mid - 1] > arr[mid]) {
                    end = mid - 1;
                } else {
                    start = mid + 1;
                }
            } // Check if mid is the first element
            else if (mid == 0) {
                if (arr[mid] > arr[mid + 1]) {
                    return arr[mid];
                } else {
                    return arr[mid + 1];
                }
            } // Check if mid is the last element
            else if (mid == arr.length - 1) {
                if (arr[mid] > arr[mid - 1]) {
                    return arr[mid];
                } else {
                    return arr[mid - 1];
                }
            }
        }
        return -1; // Return -1 if no peak element is found
    }
}
//Bitonic Array: Monotonically Increaing and then decreasing