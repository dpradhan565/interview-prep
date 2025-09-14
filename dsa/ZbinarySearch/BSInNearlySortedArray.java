public class BSInNearlySortedArray {
    // Problem Statement:
    // Given a nearly sorted array where an element at the ith position can be present at i-1, i, or i+1 position, 
    // write a function to search for a given element in this array. If the element is found, return its index; 
    // otherwise, return -1.

    // Intuition to Solve the Problem:
    // The problem can be solved using a modified binary search algorithm. In a standard binary search, we compare 
    // the target element with the middle element of the array. However, in a nearly sorted array, the target element 
    // could be at the middle index, one position before the middle index, or one position after the middle index. 
    // Therefore, we need to check these three positions during each iteration of the binary search. If the target 
    // element is not found at any of these positions, we continue the search in the left or right subarray based on 
    // the comparison with the middle element.
    // Function to perform binary search in a nearly sorted array
    public static int bSInNearlySortedArray(int[] arr, int ele) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index

        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (mid > 0 && ele == arr[mid - 1]) { // Check if the element is present at mid-1
                return mid - 1;
            } else if (mid < arr.length - 1 && ele == arr[mid + 1]) { // Check if the element is present at mid+1
                return mid + 1;
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                end = mid - 1;
            } else { // If the element is larger than mid, it can only be present in the right subarray
                start = mid + 1;
            }
        }
        return -1; // Element is not present in the array
    }

    public static void main(String[] args) {
        int[] arr = new int[]{1, 2, 3, 5, 4, 6, 7, 9, 8, 10}; // Example nearly sorted array
        int index = bSInNearlySortedArray(arr, 9); // Search for element 9
        System.out.println(index); // Print the index of the element if found, otherwise -1
    }
}

/*
Original sorted array: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
Nearly sorted array:   [1, 2, 3, 5, 4, 6, 7, 9, 8, 10]
An element that is supposed to be in the ith position can be in the i+1th position or i-1th position or ith position.
*/
