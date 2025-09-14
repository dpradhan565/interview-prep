public class BSFindFloorInSortedArray {
    // Problem Statement:
    // Given a sorted array and an element, find the floor of the element using binary search.
    // The floor of an element is the largest element in the array that is smaller than or equal to the given element.
    // If the element is not present in the array, return the index of the floor element, or -1 if no such element exists.

    // Intuition to Solve the Problem:
    // 1. Use binary search to efficiently find the floor of the element in the sorted array.
    // 2. Initialize start and end indices to the beginning and end of the array, respectively.
    // 3. Calculate the middle index to avoid overflow.
    // 4. If the element is found at the middle index, return the middle index as the floor.
    // 5. If the element is smaller than the middle element, move the end index to mid - 1 to search in the left subarray.
    // 6. If the element is larger than the middle element, update the result to the current mid index as a potential floor and move the start index to mid + 1 to search in the right subarray.
    // 7. Continue the search until the start index is less than or equal to the end index.
    // 8. Return the index of the floor element, or -1 if no such element exists.

    // Method to find the floor of an element using binary search
    // The floor of an element is the largest element in the array that is smaller than or equal to the given element
    private static int findFloorEleUsingBinarySearch(int[] arr, int ele) {
        int start = 0; // Initialize start index to the beginning of the array
        int end = arr.length - 1; // Initialize end index to the last element of the array
        int result = -1; // Variable to store the result (index of the floor element), initialized to -1

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index to avoid overflow

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than the middle element
                end = mid - 1; // Move the end index to mid - 1 to search in the left subarray
            } else { // If the element is larger than the middle element, then there is a possibility of nearest smallest in the right subarray
                result = mid; // Update the result to the current mid index as a potential floor
                start = mid + 1; // Move the start index to mid + 1 to search in the right subarray
            }
        }
        return result; // Return the index of the floor element, or -1 if not found
    }

    public static void main(String[] args) {
        int[] arr = new int[]{2, 3, 6, 7, 8, 9}; // Initialize the array with sorted elements
        int ele = 5; // Element to find the floor of
        int index = findFloorEleUsingBinarySearch(arr, ele); // Call the binary search method to find the floor
        System.out.println("Floor of element " + ele + " found at index " + index); // Print the result
    }
}
