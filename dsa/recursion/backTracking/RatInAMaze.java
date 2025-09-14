import java.util.ArrayList;
import java.util.List;

class RatInAMaze {
	public static void main(String[] args) {
		int[][] arr = {
			{1, 0, 0, 0},
			{1, 1, 0, 1},
			{0, 1, 0, 0},
			{1, 1, 1, 1}
		};
		int n = arr.length;
		List<String> result = new ArrayList<>();
		List<Choice> choices = new ArrayList<>();
		choices.add(new Choice('U', -1, 0));
		choices.add(new Choice('R', 0, 1));
		choices.add(new Choice('L', 0, -1));
		choices.add(new Choice('D', 1, 0));
		List<Character> path = new ArrayList<>();

		if (arr[0][0] == 1) {
			solve(0, 0, n, arr, path, result, choices);
		}

		System.out.println(result);
	}

	public static void solve(int x, int y, int n, int[][] arr, List<Character> path, List<String> result, List<Choice> choices) {
		if (isSolved(x, y, n)) {
			result.add(pathToString(path));
			return;
		}

		for (Choice c : choices) {
			int newX = x + c.getXValue();
			int newY = y + c.getYValue();

			if (isValid(newX, newY, arr, n)) {
				arr[newX][newY] = 0; // Mark as visited
				path.add(c.getDirection());
				solve(newX, newY, n, arr, path, result, choices);
				arr[newX][newY] = 1; // Backtrack
				path.remove(path.size() - 1);
			}
		}
	}

	public static boolean isValid(int x, int y, int[][] arr, int n) {
		return x < n && x >= 0 && y < n && y >= 0 && arr[x][y] == 1;
	}

	public static boolean isSolved(int x, int y, int n) {
		return x == n - 1 && y == n - 1;
	}

	public static String pathToString(List<Character> path) {
		StringBuilder sb = new StringBuilder();
		for (Character c : path) {
			sb.append(c);
		}
		return sb.toString();
	}
}

class Choice {
	private Character direction;
	private int dx, dy;

	Choice(Character direction, int dx, int dy) {
		this.direction = direction;
		this.dx = dx;
		this.dy = dy;
	}

	public int getXValue() {
		return this.dx;
	}

	public int getYValue() {
		return this.dy;
	}

	public Character getDirection() {
		return this.direction;
	}
}

//Time Complexity: O(4^(n*n)) because we can go in 4 directions and we have n*n cells to visit
//Space Complexity: O(n*n) for the recursion stack and the path list