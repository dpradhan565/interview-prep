public class RotateAnArrayByKPosition {

    // Function to rotate the array clockwise by k positions
    public static void reverse(int[] arr, int i,int j) {
        while (i < j) {
            swap(arr, i, j);
            i++;
            j--;
        }
    }

    // Utility method to swap two elements in the array
    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    // Main method to test the rotation
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5, 6}; // Original array
        int k = 2; // Number of positions to rotate
        int n = arr.length;

        // Ensure k is within bounds
        k = k % n;

        reverse(arr, k,n-1); 
        reverse(arr,0,k-1);
        reverse(arr,0,n-1);

        // Print the rotated array
        for (int it : arr) {
            System.out.print(it + " ");
        }
    }
}
