
class NoOfTimesSortedArrayRotated {

    // Problem Statement:
    // Given a sorted and rotated array, find the number of times the array has been rotated.
    // The rotation count can be determined by finding the index of the minimum element in the array.
    // The number of rotations is equal to the index of the minimum element.

    // Intuition to Solve the Problem:
    // 1. If the array is not rotated, the minimum element is at index 0.
    // 2. If the array is rotated, the minimum element will be the only element which is smaller than its previous element.
    // 3. Use binary search to efficiently find the minimum element's index in O(log n) time.
    // 4. The number of rotations is equal to the index of the minimum element.
    // Method to find the min index in sorted and rotated array
    //No of rotations depend on the min index
    private static int findMinEleIndex(int[] arr) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            // If the array is already sorted, return 0 rotations
            if (arr[start] <= arr[end]) {
                return start;
            }

            int mid = start + (end - start) / 2; // Calculate the middle index

            // Find the next and previous elements of mid
            int next = (mid + 1) % arr.length;
            /*
            mid + 1: This calculates the index immediately after mid.
            % arr.length: The modulo operation ensures that if mid + 1 exceeds the array length, 
            it wraps around to the beginning of the array. 
            This is useful for circular arrays.
            */
            int prev = (mid - 1 + arr.length) % arr.length;
            /*
            mid - 1: This calculates the index immediately before mid.
            + arr.length: Adding the array length ensures that the result is non-negative, even if mid - 1 is negative.
            % arr.length: The modulo operation ensures that the index wraps around to the end of the array if mid - 1 is negative.
            */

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
        int[] arrAntiClockWiseRotated = new int[]{12, 5, 7, 8, 9, 10}; // Example of an anti-clockwise rotated array
        int[] arrClockwiseRotated = new int[]{7, 8, 9, 10, 12, 5}; // Example of a clockwise rotated array

        // Find the number of anti-clockwise rotations
        int antiClockRotations = findMinEleIndex(arrAntiClockWiseRotated);
        System.out.println("Number of times array is rotated anti-clockwise: " + antiClockRotations);

        // Find the number of clockwise rotations
        int clockRotations = findMinEleIndex(arrClockwiseRotated);
        System.out.println("Number of times array is rotated clockwise: " + (arrClockwiseRotated.length - clockRotations));
    }
}
