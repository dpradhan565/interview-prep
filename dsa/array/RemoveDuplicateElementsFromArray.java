
public class RemoveDuplicateElementsFromArray {

    public static void main(String args[]) {
        int[] arr = {3, 4, 6, 6, 8};
		int[] res1= removeDuplicateElementsBruteForce(arr);
		int[] res2 = removeDuplicatesBetter( arr);

    }

    public static int[] removeDuplicateElementsBruteForce(int[] arr) {
        //take a temp array 
        int[] temp = new int[arr.length];
        temp[0] = arr[0];
        int res = 1;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] != arr[i]) {
                temp[i] = arr[i];
                res++;
            }
        }
        for (int i = 0; i < res; i++) {
            arr[i] = temp[i];
        }

        return arr;
    }

    public static int[] removeDuplicatesBetter(int[] arr) {
        int res = 1;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] != arr[i]) {
                arr[res] = arr[i];
                res++;
            }
        }

        // Print the array after removing duplicates
        System.out.print("Array after removing duplicates: ");
        for (int i = 0; i < res; i++) {
            System.out.print(arr[i] + " ");
        }
        return arr;
    }

}
