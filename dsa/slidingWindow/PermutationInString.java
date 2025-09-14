class PermutationInString {

    // Main method to check if s1's permutation exists in s2
    public boolean checkInclusion(String s1, String s2) {
        // Edge case checks
        if (s1 == null || s2 == null) return false;
        if (s1.length() > s2.length()) return false;

        // Frequency counters for characters in s1 and the current window in s2
        int[] counter1 = new int[26]; // For s1
        int[] counter2 = new int[26]; // For s2 window

        // Initialize both counters with the first window of size s1.length()
        for (int i = 0; i < s1.length(); i++) {
            counter1[s1.charAt(i) - 'a']++;
            counter2[s2.charAt(i) - 'a']++;
        }

        // Check if the first window is a valid permutation
        if (equalCheck(counter1, counter2)) return true;

        // Slide the window over s2
        for (int j = s1.length(); j < s2.length(); j++) {
            // Add the new character to the window
            counter2[s2.charAt(j) - 'a']++;

            // Remove the character that is sliding out of the window
            counter2[s2.charAt(j - s1.length()) - 'a']--;

            // Check if the current window matches the frequency of s1
            if (equalCheck(counter1, counter2)) return true;
        }

        // No permutation match found
        return false;
    }

    // Helper method to compare two frequency arrays
    public static boolean equalCheck(int[] arr1, int[] arr2) {
        for (int i = 0; i < arr1.length; i++) {
            if (arr1[i] != arr2[i]) return false;
        }
        return true;
    }
}
