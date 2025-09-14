
public class BSInBitonicArray {

    // Problem Statement:
    // Given a bitonic array (an array that is first increasing and then decreasing), 
    // write a program to find a given element in the array. If the element is found, 
    // return its index, otherwise return -1.

    // Intuition to Solve the Problem:
    // 1. First, find the peak element in the bitonic array. The peak element is the 
    //    largest element in the array and it is greater than its neighbors.
    // 2. Use binary search to find the peak element. The peak element divides the 
    //    array into two subarrays: one is strictly increasing and the other is strictly 
    //    decreasing.
    // 3. Perform binary search on the increasing subarray to find the target element.
    // 4. If the element is not found in the increasing subarray, perform binary search 
    //    on the decreasing subarray to find the target element.
    // 5. If the element is found in either of the subarrays, return its index. Otherwise, 
    //    return -1.

    public static void main(String[] args) {
        int[] arr = new int[]{1, 2, 3, 4, 3, 2}; // Initialize the array
        int peakElementIndex = findPeakElement(arr); // Call the binary search method
        int ele = 4;
        int f1 = findEleUsingBinarySearchAssceindg(arr, ele, 0, peakElementIndex);
        int f2 = findEleUsingBinarySearchDesceindg(arr, ele, peakElementIndex + 1, arr.length - 1);
        if (f1 != -1) {
            System.out.println("Found at index " + f1);
        } else if (f2 != -1) {
            System.out.println("Found at index " + f2);
        } else {
            System.out.println("Not found");
        }
    }

    private static int findPeakElement(int[] arr) {
        int start = 0;
        int end = arr.length - 1;

        while (start <= end) {
            int mid = start + (end - start) / 2; //  mid calculation

            // Check if mid is a peak element
            if (mid > 0 && mid < arr.length - 1) {
                if (arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]) {
                    return mid;
                } else if (arr[mid - 1] > arr[mid]) {
                    end = mid - 1;
                } else {
                    start = mid + 1;
                }
            } // Check if mid is the first element
            else if (mid == 0) {
                if (arr[mid] > arr[mid + 1]) {
                    return mid;
                } else {
                    return mid+1;
                }
            } // Check if mid is the last element
            else if (mid == arr.length - 1) {
                if (arr[mid] > arr[mid - 1]) {
                    return mid;
                } else {
                    return mid-1;
                }
            }
        }
        return -1; // Return -1 if no peak element is found
    }

    private static int findEleUsingBinarySearchAssceindg(int[] arr, int ele, int start, int end) {

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                end = mid - 1;
            } else { // If the element is larger than mid, it can only be present in the right subarray
                start = mid + 1;
            }
        }
        return -1; // Element is not present in the array
    }

    private static int findEleUsingBinarySearchDesceindg(int[] arr, int ele, int start, int end) {

        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index

            // Check if the element is present at the middle index
            if (ele == arr[mid]) {
                return mid; // Element found, return the index
            } else if (ele < arr[mid]) { // If the element is smaller than mid, it can only be present in the left subarray
                start = mid + 1;
            } else { // If the element is larger than mid, it can only be present in the right subarray
                end = mid - 1;
            }
        }
        return -1; // Element is not present in the array
    }
}
//Bitonic Array: Monotonically Increaing and then decreasing
