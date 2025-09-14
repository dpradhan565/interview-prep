public class Permutations {
    // Function to generate all permutations of a given string
    public static void permute(String str, String answer) {
        // Base case: If the input string is empty, print the accumulated answer
        if (str.length() == 0) {
            System.out.println(answer); // Print the permutation
            return;
        }

        // Loop through each character in the string
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i); // Pick the current character
            // Divide the string into two parts: left of the current character and right of it
            String leftSubstr = str.substring(0, i);
            String rightSubstr = str.substring(i + 1);
            // Combine the left and right substrings to exclude the current character
            String rest = leftSubstr + rightSubstr;
            // Recursive call with the remaining string and the current character added to the answer
            permute(rest, answer + ch);
        }
    }

    public static void main(String[] args) {
        // Input string
        String s = "ABC"; // Corrected variable declaration
        // Call the permute function with the input string and an empty answer string
        permute(s, "");
    }
}