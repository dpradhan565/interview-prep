class Solution {
    // Function to find the largest number after k swaps.
    public static void main(String[] args) {
        String s = "1234567890";
        int k = 3;
        Solution solution = new Solution();
        System.out.println(solution.findMaximumNum(s, k)); // Output: 9876543210
    }
    // Variable to store the maximum number found so far

    static String maxNum;

    public static void findMaximumNum(char[] num, int k, int index) {
        if (k == 0 || index == num.length) {
            return;
        }

        char maxDigit = num[index];
        for (int i = index + 1; i < num.length; i++) {
            if (num[i] > maxDigit) {
                maxDigit = num[i];
            }
        }

        for (int i = num.length - 1; i >= index; i--) {
            if (num[i] == maxDigit && num[i] != num[index]) {
                swap(num, index, i);
                String current = new String(num);
                if (current.compareTo(maxNum) > 0) {
                    maxNum = current;
                }
                findMaximumNum(num, k-1, index + 1);

                // Backtrack
                swap(num, index, i);
            }
        }
        findMaximumNum(num, k, index + 1);
    }

    private static void swap(char[] arr, int i, int j) {
        if (i == j) {
            return;
        }
        char temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public String findMaximumNum(String s, int k) {

        maxNum = s;
        findMaximumNum(s.toCharArray(), k, 0);
        return maxNum;
    }

}
