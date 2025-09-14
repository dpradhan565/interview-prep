class BSFindFirstAndLastOccurence {

    // Problem Statement:
    // Given a sorted array of integers and an element, find the first and last occurrence of the element in the array using binary search. 
    // If the element is not found in the array, return -1 for both first and last occurrences.

    // Intuition to Solve:
    // The problem can be solved using binary search by modifying the standard binary search algorithm to find the first and last occurrences separately.
    // For the first occurrence, once the element is found, continue searching in the left subarray to ensure it is the first occurrence.
    // For the last occurrence, once the element is found, continue searching in the right subarray to ensure it is the last occurrence.
    // This approach ensures that the solution has a time complexity of O(log n) due to the binary search mechanism.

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
        System.out.println("First occurrence of " + ele + " found at index " + first); // Print the first occurrence result
        System.out.println("Last occurrence of " + ele + " found at index " + last); // Print the last occurrence result
    }
}
