
class CheckIfArrayIsSorted {

    public static void main(String args[]) {
        int[] arr = {3, 4, 2, 6, 8};

        boolean result = isSortedAscending(arr);
        System.out.println("Is array sorted in ascending order? " + result);
    }

    public static boolean isSortedAscending(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) {
                return false; // Early return if not sorted
            }
        }
        return true; // All elements are in order
    }
}