class WordSearch {
    // 2D boolean array to track visited cells during DFS
    boolean visited[][];

    // Main method to check if the word exists in the board
    public boolean exist(char[][] board, String word) {
        int r = board.length;       // Number of rows
        int c = board[0].length;    // Number of columns
        visited = new boolean[r][c]; // Initialize visited matrix

        // Try to start DFS from every cell in the board
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                // If DFS from cell (i, j) finds the word, return true
                if (dfs(i, j, 0, board, word)) {
                    return true;
                }
            }
        }

        // If no path matches the word, return false
        return false;
    }

    // DFS method to search for the word starting from board[i][j]
    public boolean dfs(int i, int j, int index, char[][] board, String word) {
        // Base case: if all characters are matched
        if (index == word.length()) {
            return true;
        }

        // Boundary and validity checks
        if (i < 0 || i >= board.length || j < 0 || j >= board[0].length ||
            visited[i][j] || board[i][j] != word.charAt(index)) {
            return false;
        }

        // Mark current cell as visited
        visited[i][j] = true;

        // Explore all 4 directions: left, up, right, down
        boolean res = dfs(i, j - 1, index + 1, board, word) ||
                      dfs(i - 1, j, index + 1, board, word) ||
                      dfs(i, j + 1, index + 1, board, word) ||
                      dfs(i + 1, j, index + 1, board, word);

        // Backtrack: unmark the cell
        visited[i][j] = false;

        return res;
    }
}
//O(m⋅n⋅4 power L) where L is length of the word