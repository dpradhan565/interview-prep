class BSReverseSortedArray {

    // Problem Statement:
    // Given a reverse sorted array (sorted in descending order), write a method to find the index of a given element using binary search. 
    // If the element is not present in the array, return -1.

    // Intuition to Solve:
    // Binary search is an efficient algorithm for finding an element in a sorted array. 
    // In a reverse sorted array, the elements are arranged in descending order. 
    // The binary search algorithm can be adapted to work with a reverse sorted array by modifying the comparison logic.
    // Instead of checking if the target element is less than the middle element to search in the left subarray, 
    // we check if the target element is greater than the middle element to search in the left subarray.

    // Method to find an element using binary search in a reverse sorted array
    private static int findEleUsingBinarySearch(int[] arr, int ele) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the right subarray
                start = mid + 1;
            } else { // If the element is larger than mid, it can only be present in the left subarray
                end = mid - 1;
            }
        }
        return -1; // Element is not present in the array
    }

    public static void main(String[] args) {
        int[] arr = new int[]{18, 12, 11, 8, 6, 3}; // Initialize the array
        int ele = 12; // Element to be searched
        int index = findEleUsingBinarySearch(arr, ele); // Call the binary search method
        System.out.println("Element " + ele + " found at index " + index); // Print the result
    }
}

/*
The time complexity of the binary search algorithm is O(log n), where n is the number of elements in the array. 
This is because the algorithm repeatedly divides the search interval in half, reducing the problem size logarithmically.
*/