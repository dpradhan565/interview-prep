import java.util.HashMap;
import java.util.Map;

public class LongestRepeatingReplacement {

        public static void main(String[] args) {
        String s = "abbbds";
        int k = 2;
        int maxsizeSub = characterReplacement(s, k);
    }

    public static int characterReplacement(String s, int k) {
    if (s == null || s.length() == 0) {
        return 0;
    }
    int i = 0, j = 0; // Sliding window pointers
    int result = 0; // Result variable
    int maxCount = 0; // Count of the most frequent character in the current window
    Map<Character, Integer> map = new HashMap<>(); // Frequency map of characters in the window

    while (j < s.length()) {
        // Add current character to the map and update its count
        map.put(s.charAt(j), map.getOrDefault(s.charAt(j), 0) + 1);

        // Update maxCount with the highest frequency character in the current window
        maxCount = Math.max(maxCount, map.get(s.charAt(j)));

        // If the number of characters to change exceeds k, shrink the window
        while ((j - i + 1) - maxCount > k) {
            map.put(s.charAt(i), map.get(s.charAt(i)) - 1);
            if (map.get(s.charAt(i)) == 0) {
                map.remove(s.charAt(i));
            }
            i++; // Move the start of the window forward
        }

       // the current window size
        result = Math.max(result, j - i + 1);
        j++; // Expand the window
    }

    return result;
 }
}
