import java.util.HashMap;
import java.util.Map;

class CountAnagramOccurrence {

    // Problem Statement:
    // Given a string `s` and a pattern `p`, find the number of occurrences of anagrams of the pattern `p` in the string `s`.
    // An anagram of a string is another string that contains the same characters, only the order of characters can be different.

    // Intuition to Solve the Problem:
    // The problem can be solved using the sliding window technique along with a frequency map to keep track of the characters in the pattern `p`.
    // The idea is to maintain a window of size equal to the length of the pattern `p` and slide it over the string `s`.
    // For each window, we check if the current window contains an anagram of the pattern by comparing the frequency of characters in the window with the frequency of characters in the pattern.
    // If they match, it means the current window is an anagram of the pattern, and we increment the result count.
    public static int countAnagramOccurrence(String s, String p) {
        int res = 0;
        int k = p.length();
        Map<Character, Integer> freq = new HashMap<>();

        // 1. Initialize the frequency map for the pattern and count of distinct characters
        for (int l = 0; l < k; l++) {
            freq.put(p.charAt(l), freq.getOrDefault(p.charAt(l), 0) + 1);
        }

        int distinctCharacterCount = freq.size();
        int i = 0, j = 0;

        while (j < s.length()) {
            // 2. Calculation( Decrease the frequency of the current character )
            if (freq.containsKey(s.charAt(j))) {
                freq.put(s.charAt(j), freq.get(s.charAt(j)) - 1);
                if (freq.get(s.charAt(j)) == 0) {
                    distinctCharacterCount--;
                }
            }

            // 3. If the window size is less than k, move the end pointer
            if (j - i + 1 < k) {
                j++;
            } 
            // 4. When the window size is exactly k
            else if (j - i + 1 == k) {
                // If count is zero, we found an anagram, fetch the answer/ update the answer
                if (distinctCharacterCount == 0) {
                    res++;
                }

                //5. Before moving the start pointer, Remove the calculation(increase the frequency of the start character)
                if (freq.containsKey(s.charAt(i))) {
                    freq.put(s.charAt(i), freq.get(s.charAt(i)) + 1);
                    if (freq.get(s.charAt(i)) > 0) {
                        distinctCharacterCount++;
                    }
                }

                // 6.Slide the window
                i++;
                j++;
            }
        }

        return res;
    }

    public static void main(String[] args) {
        String s = "forxxorfxdofr";
        String p = "for";
        int c = countAnagramOccurrence(s, p);
        System.out.println("Count of anagram occurrence: " + c);
    }
}