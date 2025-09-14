
import java.util.ArrayList;

class NDigitNoWithIncreaingDigit {

    public static void main(String[] args) {
        int n = 3; // Example input
        ArrayList<Integer> result = increasingNumbers(n);
        System.out.println(result); // Output the result
    }

    public static ArrayList<Integer> increasingNumbers(int n) {
        // code here
        ArrayList<Integer> result = new ArrayList<>();
        if (n == 1) {
            for (int i = 0; i <= 9; i++) {
                result.add(i);
            }
            return result;
        }
        ArrayList<Integer> list = new ArrayList<>();
        solve(list, n, result);
        return result;

    }

    public static void solve(ArrayList<Integer> list, int n, ArrayList<Integer> result) {
        if (n == 0) {
            int ans = 0;
            for (int i = 0; i < list.size(); i++) {
                ans = ans * 10 + list.get(i);
            }
            result.add(ans);
            return;
        }
        for (int i = 1; i <= 9; i++) {
            if (list.isEmpty() || list.get(list.size() - 1) < i) {
                list.add(i);
                solve(list, n - 1, result);
                list.remove(list.size() - 1);
            }

        }
    }
}
