public class PrintSubsets {
    public static void main(String[] args) {
        String  ip = "abc";
        String op = "";
        printSubsets(ip, op); // Call the function to print subsets
        // The function will print all subsets of the input string "abc"
    }

    // Function to print all subsets of the array
    private static void printSubsets(String ip, String op) {
        // Base case: if we have considered all elements
        if (ip.length() == 0) {
            System.out.println(op);
            return;
        }
        String op1 = op; // Exclude the current element from the subset
        String op2 = op + ip.charAt(0); // Include the current element in the subset
        // Include the current element in the subset
        printSubsets(ip.substring(1),op1);
        // Exclude the current element from the subset
        printSubsets(ip.substring(1),op2);
    }
}
// This program prints all subsets of a given array using recursion. It uses a helper method to generate subsets by including or excluding each element. The main method initializes an array, calls the printSubsets method, and prints the generated subsets.
// The printSubsets method takes the input string and an output string as parameters. It recursively generates subsets by including or excluding each character from the input string. The base case is when the input string is empty, at which point it prints the output string.