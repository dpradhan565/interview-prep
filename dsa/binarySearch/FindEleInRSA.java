class FindEleInRSA {
    // Problem Statement:
    // Given a rotated sorted array and an element, find the index of the element in the array. 
    // If the element is not found, return -1. The array is sorted in ascending order and then rotated.

    // Intuition to solve the problem:
    // 1. First, find the index of the minimum element in the rotated sorted array. This index is the pivot point
    // where the array is rotated.
    // 2. Once the pivot point is found, the array is divided into two sorted subarrays.
    // 3. Perform binary search on both subarrays to find the target element.
    // 4. If the element is found in either of the subarrays, return the index. Otherwise, return -1.
    // Binary search function to find the element in a sorted array
    public static int binarySearch(int[] arr, int start, int end, int ele) {
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index
            if (arr[mid] == ele) { // Check if the middle element is the target element
                return mid; // Return the index if found
            } else if (ele > arr[mid]) { // If the target element is greater, ignore the left half
                start = mid + 1;
            } else { // If the target element is smaller, ignore the right half
                end = mid - 1;
            }
        }
        return -1; // Return -1 if the element is not found
    }

    // Function to find the index of the minimum element in a rotated sorted array
    public static int findMinEleIndex(int[] arr) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            // If the array is already sorted, return the start index
            if (arr[start] <= arr[end]) {
                return start;
            }

            int mid = start + (end - start) / 2; // Calculate the middle index

            // Find the next and previous elements of mid
            int next = (mid + 1) % arr.length;
            int prev = (mid - 1 + arr.length) % arr.length;

            // Check if the mid element is the minimum element
            if (arr[mid] <= arr[next] && arr[mid] <= arr[prev]) {
                return mid;
            } else if (arr[mid] <= arr[end]) { // If the right half is sorted, move to the left half
                end = mid - 1;
            } else if (arr[mid] >= arr[start]) { // If the left half is sorted, move to the right half
                start = mid + 1;
            }
        }
        return -1; // This line will never be reached if the input array is a rotated sorted array
    }

    public static void main(String[] args) {
        int[] arr = new int[]{7, 8, 9, 10, 12, 5, 6}; // Example clockwise rotated sorted array
        int minIndex = findMinEleIndex(arr); // Find the index of the minimum element
        int ele = 12; // Element to search for
        // Perform binary search in the left half of the array
        int firstSearch = binarySearch(arr, 0, minIndex - 1, ele);
        // Perform binary search in the right half of the array
        int secondSearch = binarySearch(arr, minIndex, arr.length - 1, ele);

        // Print the result of the search
        if (firstSearch != -1) {
            System.out.println(firstSearch);
        } else if (secondSearch != -1) {
            System.out.println(secondSearch);
        } else {
            System.out.println("Not found");
        }
    }
}
