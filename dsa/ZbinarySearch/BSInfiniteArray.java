public class BSInfiniteArray {
    // Problem Statement:
    // Given an infinite sorted array, find the position of a given element using binary search. 
    // Since the array is infinite, we do not know the upper bound. 
    // The goal is to efficiently find the element without knowing the size of the array.

    // Intuition to Solve:
    // 1. Start with a small range and gradually expand it until the target element is within the range.
    // 2. Use binary search within the identified range to find the target element.
    // 3. The range expansion is done by doubling the end index until the target element is less than the value at the end index.
    // 4. Once the range is identified, perform a standard binary search within that range to find the target element.

    // Method to find an element in an infinite array using binary search
    private static int binarySearchInfiniteArray(int[] arr, int ele) {
        int start = 0; // Initialize start index
        int end = 1; // Initialize end index
        
        // Expand the range to find the appropriate segment where the element might be present
        while (arr[end] < ele) {
            start = end; // Move start to the current end
            end = end * 2; // Double the end index
        }
        
        // Perform binary search within the identified segment
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                end = mid - 1; // Move end to mid - 1
            } else { // If the element is larger than mid, it can only be present in the right subarray
                start = mid + 1; // Move start to mid + 1
            }
        }
        return -1; // Element is not present in the array
    }

    public static void main(String[] args) {
        int[] arr = new int[]{2, 3, 5, 7, 8, 9, 11, 12, 23, 24, 26, 33, 45, 67, 78}; // Initialize the array
        int ele = 12; // Element to be searched
        int index = binarySearchInfiniteArray(arr, ele); // Call the binary search method
        System.out.println("Element " + ele + " found at index " + index); // Print the result
    }
}
