import java.util.HashMap;
import java.util.Map;

/**
 * Problem Statement:
 * Given two strings s and t, return the minimum window substring of s such that every character in t (including duplicates) is included in the window. 
 * If there is no such substring, return the empty string "".
 * 
 * Intuition:
 * The problem can be solved using the sliding window technique. We use two pointers (i and j) to represent the current window. 
 * We expand the window by moving the j pointer to the j until we have a valid window that contains all characters of t. 
 * Once we have a valid window, we try to shrink it by moving the i pointer to the j while maintaining the validity of the window. 
 * We keep track of the minimum length of the valid window found during this process.
 * 
 * Time Complexity:
 * The time complexity of this algorithm is O(n + m), where n is the length of string s and m is the length of string t. 
 * This is because each character in s is processed at most twice (once by the j pointer and once by the i pointer).
 */
public class MinimumWindowSubstring {
    public static void main(String[] args) {
        String s = "ADOBECODEBANC";
        String t = "ABBC";
        String result = minWindow(s, t);
        System.out.println("Minimum window substring: " + result);
    }

    private static String minWindow(String s, String t) {
        // Edge case: if s or t is null, or s is shorter than t, return empty string
        if (s == null || t == null || s.length() < t.length()) {
            return "";
        }

        // Create a map to count occurrences of characters in t
        Map<Character, Integer> map = new HashMap<>();
        for (char c : t.toCharArray()) {
            map.put(c, map.getOrDefault(c, 0) + 1);
        }

        // Initialize pointers and variables to track the window and minimum length
        int i = 0, j = 0, count = t.length(), minLen = Integer.MAX_VALUE;
        int minWindowStartIndex = 0;

        // Expand the window by moving the j pointer
        while (j < s.length()) {
            char rChar = s.charAt(j);
            if (map.containsKey(rChar)) {
                if (map.get(rChar) > 0) {
                    count--;
                }
                map.put(rChar, map.get(rChar) - 1);
            }
            j++;

            // If count is 0 we have a valid window having the substring 
            // shrink it by moving the i pointer
            while (count == 0) {
                if (j - i < minLen) {
                    minLen = j - i;
                    minWindowStartIndex = i;
                }
                // Before moving the left i pointer, increase the frequency of the left i character
                char lChar = s.charAt(i);
                if (map.containsKey(lChar)) {
                    map.put(lChar, map.get(lChar) + 1);
                    if (map.get(lChar) > 0) {
                        count++;
                    }
                }
                i++;
            }
        }

        // Return the minimum window substring or empty string if no valid window is found
        return minLen == Integer.MAX_VALUE ? "" : s.substring(minWindowStartIndex, minWindowStartIndex + minLen);
    }
}