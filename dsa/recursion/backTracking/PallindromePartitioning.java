
import java.util.ArrayList;
import java.util.List;

class PallindromePartitioning {

    public static void main(String[] args) {
        String s = "aab";
        PallindromePartitioning pp = new PallindromePartitioning();
        List<List<String>> result = pp.partition(s);
        System.out.println(result);
    }

    public List<List<String>> partition(String s) {
        List<List<String>> result = new ArrayList<>();
        if (s.length() == 0) {
            return result;
        }
        List<String> list = new ArrayList<>();
        solve(0, s, list, result);
        return result;
    }

    public static void solve(int start, String s, List<String> list, List<List<String>> result) {
        if (start == s.length()) {
            result.add(new ArrayList<>(list));
            return;
        }
        for (int i = start; i < s.length(); i++) {
            if (isPalindrome(s, start, i)) {
                list.add(s.substring(start, i + 1));
                solve(i + 1, s, list, result);
                list.remove(list.size() - 1);
            }
        }
    }

    public static boolean isPalindrome(String s, int left, int right) {
        while (left <= right) {
            if (s.charAt(left) != s.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}
