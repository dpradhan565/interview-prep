class BSCountOfElementInSortedArray {

/*
### Problem Statement
Given a sorted array of integers, you need to find the count of a specific element in the array. The array may contain duplicate elements, and the element to be counted is provided as input. Your task is to implement a solution that efficiently counts the occurrences of the given element using binary search.

### Intuition to Solve the Problem

To solve this problem efficiently, we can leverage the properties of the sorted array and binary search. The idea is to perform two binary searches:

1. **First Occurrence Search**: Use binary search to find the first occurrence of the element in the array. This involves modifying the binary search to continue searching in the left subarray even after finding the element, to ensure we find the first occurrence.

2. **Last Occurrence Search**: Use binary search to find the last occurrence of the element in the array. This involves modifying the binary search to continue searching in the right subarray even after finding the element, to ensure we find the last occurrence.

Once we have the indices of the first and last occurrences of the element, the count of the element in the array can be calculated as `(last occurrence index - first occurrence index + 1)`.

### Solution
The provided code implements the above approach using two helper methods `findFirstOccurence` and `findLastOccurence` to perform the binary searches for the first and last occurrences, respectively. The main method then calculates and prints the count of the element based on these indices.
*/
    // Method to find the first occurrence of an element using binary search
    private static int findFirstOccurence(int[] arr, int ele) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index
        int firstOccur = -1; // Variable to store the first occurrence index

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                firstOccur = mid; // Update the first occurrence index
                end = mid - 1; // Move to the left subarray to find the first occurrence
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                end = mid - 1;
            } else { // If the element is larger than mid, it can only be present in the right subarray
                start = mid + 1;
            }
        }
        return firstOccur; // Return the first occurrence index or -1 if not found
    }

    // Method to find the last occurrence of an element using binary search
    private static int findLastOccurence(int[] arr, int ele) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index
        int lastOccur = -1; // Variable to store the last occurrence index

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                lastOccur = mid; // Update the last occurrence index
                start = mid + 1; // Move to the right subarray to find the last occurrence
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                end = mid - 1;
            } else { // If the element is larger than mid, it can only be present in the right subarray
                start = mid + 1;
            }
        }
        return lastOccur; // Return the last occurrence index or -1 if not found
    }

    public static void main(String[] args) {
        int[] arr = new int[]{2, 4, 10, 10, 10, 14, 16, 18}; // Initialize the array
        int ele = 10; // Element to be searched
        int first = findFirstOccurence(arr, ele); // Call the method to find the first occurrence
        int last = findLastOccurence(arr, ele); // Call the method to find the last occurrence
        System.out.println("Count of " + ele + " in array " + (last - first + 1)); // Print the count of the element
    }
}