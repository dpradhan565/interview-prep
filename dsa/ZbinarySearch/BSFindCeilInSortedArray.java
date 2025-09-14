public class BSFindCeilInSortedArray {
    // Problem Statement:
    // Given a sorted array and an element, find the index of the smallest element in the array that is larger than or equal to the given element. This element is known as the "ceil" of the given element. If no such element exists, return -1.

    // Intuition to Solve the Problem:
    // The problem can be efficiently solved using binary search due to the sorted nature of the array. The idea is to use binary search to narrow down the search space by comparing the middle element of the current search range with the given element. If the middle element is equal to the given element, we have found the ceil. If the middle element is greater than the given element, it means the ceil could be the middle element or an element in the left subarray. If the middle element is smaller than the given element, the ceil must be in the right subarray. By continuously updating the search range and keeping track of the potential ceil, we can find the desired element in logarithmic time.
    // Method to find the ceil of an element using binary search
    // The ceil of an element is the {smallest element} in the array that is larger than or equal to the given element
    private static int findCeilEleUsingBinarySearch(int[] arr, int ele) {
        int start = 0; // Initialize start index to the beginning of the array
        int end = arr.length - 1; // Initialize end index to the last element of the array
        int result = -1; // Variable to store the result (index of the ceil element), initialized to -1

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index to avoid overflow

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than the middle element, then there is a possibility of nearest largest in the left subarray
                result = mid; // Update the result to the current mid index as a potential ceil
                end = mid - 1; // Move the end index to mid - 1 to search in the left subarray
            } else { // If the element is larger than the middle element
                start = mid + 1; // Move the start index to mid + 1 to search in the right subarray
            }
        }
        return result; // Return the index of the ceil element, or -1 if not found
    }

    public static void main(String[] args) {
        int[] arr = new int[]{2, 3, 6, 7, 8, 9}; // Initialize the array with sorted elements
        int ele = 5; // Element to find the ceil of
        int index = findCeilEleUsingBinarySearch(arr, ele); // Call the binary search method to find the ceil
        System.out.println("Ceil of element " + ele + " found at index " + index); // Print the result
    }
}
