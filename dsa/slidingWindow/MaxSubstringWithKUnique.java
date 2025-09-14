import java.util.HashMap;
import java.util.Map;

class MaxSubstringWithKUnique {
    // Problem Statement:
    // Given a string s and an integer k, find the length of the longest substring that contains exactly k unique characters.
    // If there is no such substring, return 0.

    // Method to find the maximum size of substring with exactly k unique characters
    public static int maxSubstringWithKUnique(String s, int k) {

        if (s == null || s.length() == 0 || k <= 0 || k > s.length()) {
            return 0;
        }
        int i = 0, j = 0, maxSubStrSize = 0;
        Map<Character, Integer> map = new HashMap<>();

        // Iterate through the string
        while (j < s.length()) {
            // Add the current character to the map or update its count
            map.put(s.charAt(j), map.getOrDefault(s.charAt(j), 0) + 1);

            // If the size of the map exceeds k, shrink the window from the left as unique characters exceed k
            while (map.size() > k) {
                map.put(s.charAt(i), map.get(s.charAt(i)) - 1);
                if (map.get(s.charAt(i)) == 0) {
                    map.remove(s.charAt(i));
                }
                i++;
            }

            // If the size of the map is exactly k, update the maximum size
            if (map.size() == k) {
                maxSubStrSize = Math.max(j - i + 1, maxSubStrSize);
            }

            // Move the end of the window to the right
            j++;
        }
        return maxSubStrSize; // Return the maximum size of substring with k unique characters
    }

    public static void main(String[] args) {
        String s = "abbbds";
        int k = 2;
        int maxsizeSub = maxSubstringWithKUnique(s, k);
        System.out.println("Maximum substring size with " + k + " unique characters is: " + maxsizeSub);
    }
}
