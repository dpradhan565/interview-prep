// This program sorts an array using recursion. It uses a helper method to insert elements into the sorted part of the array.
// The main method initializes an array, calls the sort method, and prints the sorted array.
class SortAnArray {
    public static void main(String[] args) {
        int array[] = new int[]{1, 4, 2}; // Initialize the array
        sort(array, array.length); // Call the sort method
        for (int i = 0; i < array.length; i++) {
            System.out.print(array[i] + " "); // Print the sorted array
        }
    }

    // Recursive method to sort the array
    public static void sort(int array[], int length) {
        if (length == 1) { // Base case: if the array has only one element, it is already sorted
            return;
        }
        int lastElement = array[length - 1]; // Get the last element of the current array
        sort(array, length - 1); // Recursively sort the first length-1 elements
        insert(array, length-1, lastElement); // Insert the last element into the sorted part of the array
    }

    // Recursive method to insert an element into the sorted part of the array
    public static void insert(int[] array, int size, int element) {
        if (size == 0 || array[size - 1] <= element) { // Base case: if the size is 0 or the last element is less than or equal to the element
            array[size] = element; // Insert the element at the current position
            return;
        }
        int lastValue = array[size - 1]; // Store the last value
        insert(array, size - 1, element); // Recursively insert the element into the sorted part of the array
        array[size] = lastValue; // Restore the last value at the current position
    }
}