import java.util.ArrayList;
import java.util.List;

class BSMinDiffEleInSortedArray {

    /*
    Problem Statement:
    Given a sorted array of integers and a target value, find the element in the array that has the minimum difference with the target value. If there are two elements with the same difference, return both elements.

    Intuition:
    To solve this problem, we can use a binary search approach to efficiently find the element closest to the target value. The binary search will help us narrow down the potential candidates by repeatedly dividing the search interval in half. Once we have narrowed down the search interval to a single element or two adjacent elements, we can determine which one has the minimum difference with the target value. This approach ensures that we find the closest element(s) in logarithmic time complexity, O(log n).
    */
    public static void main(String[] args) {
        int[] arr = new int[]{1, 3, 8, 10, 15}; // Initialize the array
        int target = 12; // Initialize the target element
        List<Integer> resuList = findMinDiffElement(arr, target); // Call the binary search method
        System.out.println("Element closest to target is " + resuList); // Print the result
    }

    public static List<Integer> findMinDiffElement(int[] arr, int target) {
        int start = 0;
        int end = arr.length - 1;
        List<Integer> res = new ArrayList<>();
        
        // Binary search to find the closest element
        while (start <= end) {
            int mid = start + (end - start) / 2;
            if (arr[mid] == target) {
                res.add(arr[mid]);
                return res; // Target found, return the element
            } else if (arr[mid] < target) {
                start = mid + 1; // Move to the right half
            } else {
                end = mid - 1; // Move to the left half
            }
        }
        
        // Check bounds to avoid ArrayIndexOutOfBoundsException
        if (start < arr.length) {
            res.add(arr[start]); // Closest element greater than target
        }
        if (end >= 0) {
            res.add(arr[end]); // Closest element less than target
        }
        
        return res;
    }
}
