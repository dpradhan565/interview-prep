
import java.util.Arrays;

public class MedianOfSortedArrays {

    //1.Creating correct Partition Size, for odd and even length arrays, the partition size is (m+n+1)/2, left pool will have one more element than right pool.
    //2.Find l1,r1,l2,r2 and check for edge cases:
    //   - l1 is the last element of the left partition of nums1.
    //   - r1 is the first element of the right partition of nums1.
    //   - l2 is the last element of the left partition of nums2.
    //   - r2 is the first element of the right partition of nums2.
    //3. For checking the correctness of the partition, we need to ensure that the maximum element of the left pool is less than or equal to the minimum element of the right pool.
    //4.Find median based on the total number of elements:
    //   - If the total number of elements is odd, the median is the maximum of the left pool.
    //   - If even, the median is the average of the maximum of the left pool and the minimum of the right pool.
    public double findMedianSortedArraysBinarySearch(int[] nums1, int[] nums2) {
        // Ensure binary search is applied on the smaller array
        if (nums1.length > nums2.length) {
            return findMedianSortedArraysBinarySearch(nums2, nums1);
        }

        int low = 0;
        int high = nums1.length;
        int m = nums1.length; // Length of first array
        int n = nums2.length;  // Length of second array


        // Total number of elements in the left half of the combined array 
        int elementsInLeftPartition = (m+n+1) / 2;

        // Binary search on the smaller array, to get partition index
        // The partition index divides the array into two halves, left half = 0 to partition1-1 and right half = partition1 to end
        // The left half contains the first half of the combined array, and the right half contains the second half.
        while (low <= high) {
            // Partition index for nums1 array
            int partition1 = low + (high - low) / 2;

            // Partition index for nums2 to complete the left half 
            int partition2 = elementsInLeftPartition - partition1;

            // Edge values around the partition in nums1
            int l1 = (partition1 > 0) ? nums1[partition1 - 1] : Integer.MIN_VALUE;
            int r1 = (partition1 < nums1.length) ? nums1[partition1] : Integer.MAX_VALUE;

            // Edge values around the partition in nums2
            int l2 = (partition2 > 0) ? nums2[partition2 - 1] : Integer.MIN_VALUE;
            int r2 = (partition2 < nums2.length) ? nums2[partition2] : Integer.MAX_VALUE;

            // Check if we have a valid partition
            //For checking the correctness of the partition,
            // we need to ensure that the maximum element of the left pool is less than or equal to the minimum element of the right pool.
            if (l1 <= r2 && l2 <= r1) {
                // If total number of elements is odd, return max of left half
                if (n % 2 == 1) {
                    return Math.max(l1, l2);
                } else {
                    // If even, return average of max of left and min of right
                    return ((double) Math.max(l1, l2) + Math.min(r1, r2)) / 2.0;
                }
            } // If l1 is too big, move partition left
            else if (l1 > r2) {
                high = partition1 - 1;
            } // If l2 is too big, move partition right
            else if(l2 > r1) {
                low = partition1 + 1;
            }
        }

        // Should never reach here if inputs are valid
        return 0;
    }

   public double findMedianSortedArrayMergeSort(int[] nums1, int[] nums2) {
        int m = nums1.length;  // Length of first array
        int n = nums2.length;  // Length of second array

        int m1 = -1, m2 = -1;  // Variables to store the last two elements seen during merge
        int i = 0, j = 0;      // Pointers for nums1 and nums2

        // Loop until we reach the middle of the merged array
        for (int count = 0; count <= (m + n) / 2; count++) {
            m2 = m1;  // Store the previous median candidate

            // Choose the smaller current element from nums1 or nums2
            if (i < m && j < n) {
                m1 = (nums1[i] < nums2[j]) ? nums1[i++] : nums2[j++];
            } else if (i < m) {
                m1 = nums1[i++];  // Take from nums1 if nums2 is exhausted
            } else {
                m1 = nums2[j++];  // Take from nums2 if nums1 is exhausted
            }
        }

        // If total length is odd, return the middle element
        if ((m + n) % 2 == 1) {
            return m1;
        } else {
            // If even, return the average of the two middle elements
            return (m1 + m2) / 2.0;
        }
    }
    public double findMedianSortedArraysBruteForce(int[] nums1, int[] nums2) {
        // Create a new array to hold all elements from nums1 and nums2
        int[] nums3 = new int[nums1.length + nums2.length];
        int i = 0, j = 0, k = 0;

        // Copy all elements from nums1 into nums3
        while (i < nums1.length) {
            nums3[k++] = nums1[i++];
        }

        // Copy all elements from nums2 into nums3
        while (j < nums2.length) {
            nums3[k++] = nums2[j++];
        }

        // Sort the merged array
        Arrays.sort(nums3);

        // Total number of elements in the merged array
        int n = nums3.length;

        // If the total number of elements is odd, return the middle element
        if (n % 2 == 1) {
            return nums3[n / 2];
        } else {
            // If even, return the average of the two middle elements
            return (nums3[n / 2] + nums3[n / 2 - 1]) / 2.0;
        }
    }

}
