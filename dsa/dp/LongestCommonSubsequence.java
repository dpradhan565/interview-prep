import java.util.Arrays;

class LongestCommonSubsequence {

    // Main method to initiate LCS calculation
    public int longestCommonSubsequence(String text1, String text2) {
        int m = text1.length(); // Length of first string
        int n = text2.length(); // Length of second string

        // Create a memoization table initialized with -1
        int[][] dp = new int[m][n];
        for (int[] row : dp) {
            Arrays.fill(row, -1); // Fill each cell with -1 to indicate uncomputed values
        }

        // Start recursive LCS computation from the last indices of both strings
        return lcs(text1, text2, m - 1, n - 1, dp);
    }

    // Recursive helper method to compute LCS with memoization
    public static int lcs(String text1, String text2, int m, int n, int[][] dp) {
        // Base case: if either string is exhausted, LCS is 0
        if (m < 0 || n < 0) {
            return 0;
        }

        // If already computed, return the stored value
        if (dp[m][n] != -1) {
            return dp[m][n];
        }

        // If characters match, include them in LCS and move diagonally
        if (text1.charAt(m) == text2.charAt(n)) {
            dp[m][n] = 1 + lcs(text1, text2, m - 1, n - 1, dp);
        } else {
            // If characters don't match, take the max of excluding one character from either string
            dp[m][n] = Math.max(
                lcs(text1, text2, m, n - 1, dp),
                lcs(text1, text2, m - 1, n, dp)
            );
        }

        return dp[m][n]; // Return the computed value
    }
}