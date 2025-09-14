
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The GroupAnagram class provides a method to group an array of strings into
 * anagrams.
 *
 * <p>
 * Description:</p>
 * The `groupAnagram` method takes an array of strings and groups them into
 * lists of anagrams. An anagram is a word formed by rearranging the letters of
 * another word. For example, "cat" and "tac" are anagrams.
 *
 * <p>
 * Intuition:</p>
 * The method uses a HashMap to store the grouped anagrams. The key is a sorted
 * version of the string, and the value is a list of strings that are anagrams
 * of each other. By sorting each string and using it as a key, all anagrams
 * will have the same key and can be grouped together.
 *
 * <p>
 * Time Complexity:</p>
 * The time complexity of the `groupAnagram` method is O(N * K log K), where N
 * is the number of strings in the array and K is the maximum length of a
 * string. This is because we need to sort each string, which takes O(K log K)
 * time, and we do this for each of the N strings.
 */
class GroupAnagram {

    public static void main(String[] args) {
        String[] arr = {"cat", "dog", "tac", "god", "act"};
        List<List<String>> resultMap = groupAnagram(arr);
        System.out.println("Grouped Anagrams: " + resultMap);
        List<List<String>> resultSort = new GroupAnagram().groupAnagramsSortString(arr);
        System.out.println("Grouped Anagrams using Sort: " + resultSort);
        List<List<String>> resultBruteForce = new GroupAnagram().groupAnagramsBruteForce(arr);
        System.out.println("Grouped Anagrams using Brute Force: " + resultBruteForce);  
    }

    public List<List<String>> groupAnagramsBruteForce(String[] strs) {
    int[] visited = new int[strs.length];
    List<List<String>> result = new ArrayList<>();

    for (int i = 0; i < strs.length; i++) {
        if (visited[i] == 1) continue;

        List<String> group = new ArrayList<>();
        group.add(strs[i]);
        visited[i] = 1;

        for (int j = i + 1; j < strs.length; j++) {
            if (visited[j] == 0 && isAnagram(strs[i], strs[j])) {
                visited[j] = 1;
                group.add(strs[j]);
            }
        }

        result.add(group);
    }

    return result;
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
    //Time Complexity: O(N * K log K) where N is the number of strings and K is the maximum length of a string.
    //Space Complexity: O(N * K) for storing the grouped anagrams.
public List<List<String>> groupAnagramsSortString(String[] strs) {
    Map<String, List<String>> map = new HashMap<>();

    for (String str : strs) {
        char[] chars = str.toCharArray();
        Arrays.sort(chars);
        String key = new String(chars);

            if (!map.containsKey(key)) {
                map.put(key, new ArrayList<>());
            }
            map.get(key).add(str);
    }

    return new ArrayList<>(map.values());
}

//Time Complexity: O(N * K) where N is the number of strings and K is the maximum length of a string.
//Space Complexity: O(N * K) for storing the grouped anagrams.
    public static List<List<String>> groupAnagram(String[] arr) {
        HashMap<String, List<String>> map = new HashMap<>();
        for (String str : arr) {
            // Create a character array to count occurrences of each letter
            // 'a' to 'z' corresponds to indices 0 to 25    
            char[] charArr = new char[26];
            for (char c : str.toCharArray()) {
                charArr[c - 'a']++;
            }
            String key = new String(charArr);
            if (!map.containsKey(key)) {
                map.put(key, new ArrayList<>());
            }
            map.get(key).add(str);
        }
        return new ArrayList<>(map.values());

    }
}
