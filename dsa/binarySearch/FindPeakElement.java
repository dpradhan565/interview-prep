public class FindPeakElement {

    // Function to find a peak element in the array
    // A peak element is an element that is greater than its neighbors
    public static void main(String[] args) {
        int[] arr = new int[]{1, 2, 3, 1}; // Initialize the array
        int peakElement = findPeakElement(arr); // Call the binary search method
        System.out.println("Peak element is " + peakElement); // Print the result
    }

    private static int findPeakElement(int[] arr) {
        int start = 0;
        int end = arr.length - 1;
        
        while (start <= end) {
            int mid = start + (end - start) / 2; //  mid calculation
            
            // Check if mid is a peak element
            if (mid > 0 && mid < arr.length - 1) {
                if (arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]) {
                    return arr[mid];
                } else if (arr[mid - 1] > arr[mid]) {
                    end = mid - 1;
                } else {
                    start = mid + 1;
                }
            } 
            // Check if mid is the first element
            else if (mid == 0) {
                if (arr[mid] > arr[mid + 1]) {
                    return arr[mid];
                } else {
                    return arr[mid + 1];
                }
            } 
            // Check if mid is the last element
            else if (mid == arr.length - 1) {
                if (arr[mid] > arr[mid - 1]) {
                    return arr[mid];
                } else {
                    return arr[mid - 1];
                }
            }
        }
        return -1; // Return -1 if no peak element is found
    }
}