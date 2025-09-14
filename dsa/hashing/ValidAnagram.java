import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Problem Statement:
 * Given two strings s and t, write a function to determine if t is an anagram of s.
 * An Anagram is a word or phrase formed by rearranging the letters of a different word or phrase,
 * typically using all the original letters exactly once.
 *
 * Intuition:
 * To determine if two strings are anagrams, we can use a frequency count approach.
 * We maintain an array to count the frequency of each character in the first string and
 * decrement the count for each character in the second string. If the two strings are anagrams,
 * the frequency count array should be all zeros at the end.
 *
 * Time Complexity:
 * The time complexity of this approach is O(n), where n is the length of the strings.
 * This is because we iterate through the strings a constant number of times.
 */


public class ValidAnagram {

    public boolean isAnagramAfterSorting(String s, String t) {
    if (s.length() != t.length()) {
        return false;
    }
    char[] sChar = s.toCharArray();
    char[] tChar = t.toCharArray();
    Arrays.sort(sChar);
    Arrays.sort(tChar);
    for (int i = 0; i < sChar.length; i++) {
        if (sChar[i] != tChar[i]) {
            return false; // ✅ Fix: You missed the return statement here
        }
    }
    return true;
}

    public boolean isAnagramFrequencyMap(String s, String t) {
    if (s.length() != t.length()) {
        return false;
    }

    Map<Character, Integer> map = new HashMap<>();
    for (int i = 0; i < s.length(); i++) {
        char ch = s.charAt(i);
        map.put(ch, map.getOrDefault(ch, 0) + 1); 
    }

    for (int i = 0; i < t.length(); i++) {
        char ch = t.charAt(i);
        if (!map.containsKey(ch)) {
            return false;
        }
        map.put(ch, map.get(ch) - 1);
        if (map.get(ch) == 0) {
            map.remove(ch);
        }
    }

    return map.isEmpty(); 
}

    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
            count[t.charAt(i) - 'a']--;
        }
        
        for (int i : count) {
            if (i != 0) {
                return false;
            }
        }
        
        return true;

    }
}