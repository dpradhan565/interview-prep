public class BSNextAlphabeticalElement {
    
    // Problem Statement:
    // Given a sorted array of characters and a target character, find the smallest character in the array that is larger than the target character. If no such character exists, return the target character itself.

    // Intuition:
    // The problem can be solved using a binary search approach. The idea is to use the properties of the sorted array to efficiently find the next alphabetical element. By comparing the middle element of the current search range with the target character, we can decide whether to search in the left half or the right half of the array. If the middle element is greater than the target character, it becomes a potential candidate for the result, and we continue searching in the left half. If the middle element is less than or equal to the target character, we search in the right half. This process continues until the search range is exhausted, and the result will be the smallest character that is larger than the target character.
    // Method to find the next alphabetical element using binary search
    private static char findNextAlphabeticalElement(char[] arr, char c) {
        int start = 0; // Initialize start index
        int end = arr.length - 1; // Initialize end index
        char result = c; // Initialize result with the given character
        
        // Loop until the start index is less than or equal to the end index
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate the middle index
            
            // Check if the character at the middle index is equal to the given character
            if (c == arr[mid]) {
                start = mid + 1; // Move the start index to the right of mid
            } else if (arr[mid] > c) { // If the character at mid is greater than the given character
                result = arr[mid]; // Update result to the current mid character
                end = mid - 1; // Move the end index to the left of mid
            } else { // If the character at mid is less than the given character
                start = mid + 1; // Move the start index to the right of mid
            }
        }
        return result; // Return the result character
    }

    public static void main(String[] args) {
        char[] arr = new char[]{'a', 'b', 'g', 'h', 'o', 'z'}; // Initialize the character array
        char nextChar = findNextAlphabeticalElement(arr, 'b'); // Find the next alphabetical element after 'b'
        System.out.println(nextChar); // Print the result
    }
}
