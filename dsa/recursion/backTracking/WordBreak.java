import java.util.ArrayList;
import java.util.List;

class WordBreak {

    // Main method to return all valid sentences formed from string `s` using words from `wordDict`
    public List<String> wordBreak(String s, List<String> wordDict) {
        List<String> result = new ArrayList(); // Stores all valid sentences
        StringBuilder sentence = new StringBuilder(); // Used to build sentences during recursion
        solve(s, 0, result, sentence, wordDict); // Start recursive backtracking from index 0
        return result;
    }

    // Recursive helper method to explore all valid word combinations
    public static void solve(String s, int index, List<String> result, StringBuilder sentence, List<String> wordDict) {
        // Base case: if we've reached the end of the string, add the built sentence to the result
        if (index == s.length()) {
            result.add(sentence.toString().trim()); // Trim to remove trailing space
            return;
        }

        // Try every possible substring starting from current index
        for (int i = index; i < s.length(); i++) {
            String word = s.substring(index, i + 1); // Extract substring from index to i

            // If the word exists in the dictionary
            if (isPresent(word, wordDict)) {
                int lenBeforeAppend = sentence.length(); // Save current length for backtracking
                sentence.append(word); // Add the word to the sentence
                sentence.append(" ");  // Add a space after the word

                // Recurse from the next index
                solve(s, i + 1, result, sentence, wordDict);

                // Backtrack: remove the word and space added earlier
                sentence.delete(lenBeforeAppend, sentence.length());
            }
        }
    }

    // Helper method to check if a word exists in the dictionary
    public static boolean isPresent(String word, List<String> wordDict) {
        return wordDict.contains(word);
    }
}
