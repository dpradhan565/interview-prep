class FindMinEleInRSA {
    public static void main(String[] args) {
        int[] arr = {4, 5, 6, 7, 0, 1, 2};
        System.out.println(findMinEleInRotatedSortedArray(arr)); // Output: 0
    }

    public static int findMinEleInRotatedSortedArray(int[] arr) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index
     // If the array is already sorted, return the start element
            if (arr[start] <= arr[end]) {
                return arr[start];
            }
        // Loop until the start index is less than or equal to the end index
        while (start <= end) {

            int mid = start + (end - start) / 2; // Calculate the middle index

            // Find the next and previous elements of mid
            int next = (mid + 1) % arr.length;
            int prev = (mid - 1 + arr.length) % arr.length;

            // Check if the mid element is the minimum element
            if (arr[mid] <= arr[next] && arr[mid] <= arr[prev]) {
                return arr[mid]; // Return the minimum element
            } else if (arr[mid] <= arr[end]) { // If the right half is sorted, move to the left half
                end = mid - 1;
            } else if (arr[mid] >= arr[start]) { // If the left half is sorted, move to the right half
                start = mid + 1;
            }
        }
        return -1; // This line will never be reached if the input array is a rotated sorted array
    }
}