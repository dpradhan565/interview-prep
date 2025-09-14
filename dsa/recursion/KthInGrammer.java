class KthInGrammer {

    public static void main(String[] args) {
        int n = 4, k = 5;
        // Print the k-th symbol in the n-th row of the grammar sequence
        System.out.println(kthGrammar(n, k));
    }

    private static int kthGrammar(int n, int k) {
        // Base case: if we are at the first row and first position, return 0
        if (k == 1 && n == 1) {
            return 0;
        }
        // Calculate the middle index of the current row
        int mid = (int) Math.pow(2, n - 1) / 2;
        int kth = 0;
        // If k is less than or equal to mid, the k-th symbol is in the first half
        if (k <= mid) {
            kth = kthGrammar(n - 1, k);
        } else {
            // If k is greater than mid, the k-th symbol is in the second half
            // The symbol is the complement of the corresponding symbol in the first half
            kth = kthGrammar(n - 1, k - mid) == 0 ? 1 : 0;
        }
        return kth;
    }
}
