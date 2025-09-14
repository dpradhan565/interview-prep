import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * This class provides a method to find the length of the longest consecutive
 * sequence in an unsorted array of integers.
 */
public class LongestConsecutiveSequence {

    public static void main(String[] args) {
        int[] nums = {100, 4, 200, 1, 3, 2};

        // Brute force approach
        int longestBruteForce = longestConsecutiveSequenceBruteForce(nums);
        System.out.println("Longest consecutive sequence (Brute Force): " + longestBruteForce);

        // Better approach using sorting
        int longestBetter = longestConsecutiveBetter(nums);
        System.out.println("Longest consecutive sequence (Better): " + longestBetter);

        // Optimal approach using HashSet
        int longest = longestConsecutive(nums);
        System.out.println("Longest consecutive sequence: " + longest);
    }

    /**
     * Brute force approach to find the longest consecutive sequence.
     * Time Complexity: O(n^2) due to nested loops and linear search.
     * Space Complexity: O(1).
     */
    public static int longestConsecutiveSequenceBruteForce(int[] nums) {
        int longest = 0; // Initialize the longest sequence length
        // Iterate through each element in the array
        for (int i = 0; i < nums.length; i++) {
            int x = nums[i];
            int count = 1;

            // Check for consecutive elements using linear search
            while (linearSearch(nums, x + 1)) {
                count++;
                x++;
            }

            // Update the longest sequence length
            longest = Math.max(longest, count);
        }
        return longest;
    }

    /**
     * Helper method to perform a linear search in the array.
     * Time Complexity: O(n).
     */
    public static boolean linearSearch(int[] arr, int num) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == num) {
                return true;
            }
        }
        return false;
    }

    /**
     * Better approach to find the longest consecutive sequence using sorting.
     * Time Complexity: O(n log n) due to sorting.
     * Space Complexity: O(1) (ignoring sorting space).
     */
    public static int longestConsecutiveBetter(int[] nums) {
        Arrays.sort(nums); // Sort the array
        int currSeqCount = 0; // Current sequence count
        int longestSeqCount = 1; // Longest sequence count
        int lastMin = Integer.MIN_VALUE; // Track the last minimum value

        // Iterate through the sorted array
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] - 1 == lastMin) { // Check if current number is consecutive
                currSeqCount++;
                lastMin = nums[i];
            } else if (nums[i] != lastMin) { // Reset sequence count for non-consecutive numbers
                currSeqCount = 1;
                lastMin = nums[i];
            }
            // Update the longest sequence count
            longestSeqCount = Math.max(longestSeqCount, currSeqCount);
        }
        return longestSeqCount;
    }

    /**
     * Optimal approach to find the longest consecutive sequence using a HashSet.
     * Time Complexity: O(n).
     * Space Complexity: O(n).
     */
    public static int longestConsecutive(int[] nums) {
        Set<Integer> numSet = new HashSet<>();

        // Add all elements to the HashSet
        for (int num : nums) {
            numSet.add(num);
        }

        int longest = 0; // Initialize the longest sequence length

        // Iterate through the HashSet
        for (int num : numSet) {
            // Check if the current number is the start of a sequence
            if (!numSet.contains(num - 1)) {
                int length = 1;

                // Count the length of the sequence
                while (numSet.contains(num + length)) {
                    length++;
                }

                // Update the longest sequence length
                longest = Math.max(longest, length);
            }
        }
        return longest;
    }
}
