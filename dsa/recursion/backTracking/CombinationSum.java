import java.util.ArrayList;
import java.util.List;

class CombinationSum {
    List<List<Integer>> result = new ArrayList<>();

    public List<List<Integer>> combinationSum(int[] candidates, int target) {
        List<Integer> current = new ArrayList<>();
        dfs(0, current, 0, candidates, target);
        return result;
    }

    public void dfs(int i, List<Integer> current, int total, int[] candidates, int target) {
        if (total == target) {
            result.add(new ArrayList<>(current)); // Make a copy to avoid reference issues
            return;
        }
        if (total > target || i == candidates.length) {
            return;
        }

        // Include current candidate
        current.add(candidates[i]);
        dfs(i, current, total + candidates[i], candidates, target);
        current.remove(current.size() - 1); // Backtrack

        // Skip current candidate
        dfs(i + 1, current, total, candidates, target);
    }
}
