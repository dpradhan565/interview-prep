class MaximumSwap {
    public static void main(String[] args) {
        MaximumSwap ms = new MaximumSwap();
        int num = 2736;
        System.out.println("Maximum Swap: " + ms.maximumSwap(num)); // Output: 7236
    }
    // Function to find the maximum number after swapping two digits
    public int maximumSwap(int num) {
        String numberStr = Integer.toString(num);
        int[] digits = new int[numberStr.length()];
        for (int i = 0; i < numberStr.length(); i++) {
            digits[i] = Character.getNumericValue(numberStr.charAt(i));
        }
        int[] l = new int[]{num}; // Initialize with the original number
        solve(digits, 0, 1, l); // Pass the array
        return l[0]; // Return the updated value
    }

    public static void solve(int[] arr, int start, int k, int[] ans) {
        if (k == 0 || start == arr.length-1) {
            int temp = 0;
            for (int i = 0; i < arr.length; i++) {
                temp = temp * 10 + arr[i];
            }
            ans[0] = Math.max(ans[0], temp); // Update only if the new value is greater
            return;
        }
  
        int max = findMax(arr, start);
        for (int i = start + 1; i < arr.length; i++) {
            int val = arr[i];
            if (val > arr[start] && val == max) {
                swap(arr, start, i);
                solve(arr, start + 1, k - 1, ans); // Corrected recursive call
                swap(arr, start, i);
            }
        }
        solve(arr, start + 1, k , ans); // Call the function without swapping
    }

    public static int findMax(int[] arr, int start) {
        int max = -1;
        for (int i = start + 1; i < arr.length; i++) {
            int val = arr[i];
            if (val > max) {
                max = val;
            }
        }
        return max;
    }

    public static void swap(int[] arr, int a, int b) {
        int temp = arr[a];
        arr[a] = arr[b];
        arr[b] = temp;
    }
}