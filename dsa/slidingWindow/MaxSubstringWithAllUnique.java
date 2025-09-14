
import java.util.HashMap;
import java.util.Map;

/**
 * This class provides a method to find the maximum size of a substring in a
 * given string where all characters in the substring are unique.
 *
 * Problem Statement: Given a string `s`, find the length of the longest
 * substring that contains all unique characters. The substring must not contain
 * any duplicate characters.
 *
 * Intuition: - The problem can be solved using the sliding window technique. -
 * Use two pointers (`i` and `j`) to represent the start and end of the current
 * window. - Use a HashMap to keep track of the frequency of characters in the
 * current window. - If the size of the HashMap (number of unique characters) is
 * less than the window size, it means there are duplicate characters, so shrink
 * the window from the left. - Keep track of the maximum window size where all
 * characters are unique.
 *
 * Method: - `maxSubstringWithKUnique(String s)`: This method takes a string `s`
 * as input and returns the length of the longest substring with all unique
 * characters.
 *
 * Code Explanation: - Check for edge cases where the input string is null or
 * empty. - Initialize two pointers (`i` and `j`) and a variable `maxSubStrSize`
 * to store the result. - Use a HashMap to store the frequency of characters in
 * the current window. - Expand the window by moving the `j` pointer and
 * add/update the character in the HashMap. - If the size of the HashMap is less
 * than the window size, shrink the window by moving the `i` pointer. - Update
 * the maximum substring size whenever a valid window is found. - Return the
 * maximum size of the substring with all unique characters.
 *
 * Example: Input: "abbds" Output: Maximum substring size with all unique
 * characters is: 4 Explanation: The substring "abbd" has all unique characters
 * and is the longest.
 */
class MaxSubstringWithAllUnique {

// Method to find the length of the longest substring without repeating characters
    public int lengthOfLongestSubstring(String s) {
        int n = s.length(); // Get the length of the input string
        int longest = Integer.MIN_VALUE; // Initialize the longest length to the smallest possible integer

        // Outer loop to consider each character as the starting point of a substring
        for (int i = 0; i < n; i++) {
            int[] visited = new int[26]; // Array to track visited lowercase letters (assuming only 'a' to 'z')

            // Inner loop to expand the substring from index i to j
            for (int j = i; j < n; j++) {
                // If the character has already been seen in the current substring, break
                if (visited[s.charAt(j) - 'a'] == 1) {
                    break;
                } else {
                    // Update the longest substring length if current is longer
                    longest = Math.max(longest, j - i + 1);
                    // Mark the character as visited
                    visited[s.charAt(j) - 'a'] = 1;
                }
            }
        }

        return longest; // Return the length of the longest substring found
    }

    public static int maxSubstringAllUnique(String s) {

        if (s == null || s.length() == 0) {
            return 0;
        }
        int i = 0, j = 0, maxSubStrSize = 0;
        Map<Character, Integer> map = new HashMap<>();

        // Iterate through the string
        while (j < s.length()) {
            // Add the current character to the map or update its count
            map.put(s.charAt(j), map.getOrDefault(s.charAt(j), 0) + 1);
            while (map.size() < j - i + 1) {
                map.put(s.charAt(i), map.get(s.charAt(i)) - 1);
                if (map.get(s.charAt(i)) == 0) {
                    map.remove(s.charAt(i));
                }
                i++; // Move the start of the window to the right
            }
            maxSubStrSize = Math.max(maxSubStrSize, j - i + 1); // Update max substring size
            j++; // Move the end of the window to the right
        }
        return maxSubStrSize; // Return the maximum size of substring with k unique characters
    }

    public static void main(String[] args) {
        String s = "abbds";
        int maxsizeSub = maxSubstringAllUnique(s);
        System.out.println("Maximum substring size with all unique characters is: " + maxsizeSub);
    }
}
