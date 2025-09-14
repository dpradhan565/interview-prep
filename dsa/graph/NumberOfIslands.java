import java.util.LinkedList;
import java.util.Queue;

class NumberOfIslands {

    // Given a 2D grid of '1's (land) and '0's (water), return the number of islands.
    // An island is surrounded by water and is formed by connecting adjacent lands horizontally or vertically.  
    public static void main(String[] args) {
        char[][] grid = {
            {'1', '1', '1', '1', '0'},
            {'1', '1', '0', '1', '0'},
            {'1', '1', '0', '0', '0'},
            {'0', '0', '0', '1', '1'}
        };
        NumberOfIslands obj = new NumberOfIslands();
        int result = obj.numIslands(grid);
        System.out.println("Number of islands: " + result);
    }

    public int numIslands(char[][] grid) {
        int islandCount = 0;
        int n = grid.length;
        int m = grid[0].length;
        int[][] visited = new int[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i][j] == '1' && visited[i][j] != 1) {
                    visited[i][j] = 1;
                    bfs(grid, visited, new Coordinate(i, j), n, m);
                    islandCount++;
                }
            }
        }
        return islandCount;

    }

    public void bfs(char[][] grid, int[][] visited, Coordinate coordinate, int n, int m) {
        Queue<Coordinate> queue = new LinkedList<>();
        queue.add(coordinate);
        int[] dr = {0, -1, 0, +1};
        int[] dc = {-1, 0, +1, 0};
        while (!queue.isEmpty()) {
            coordinate = queue.poll();
            int row = coordinate.row;
            int col = coordinate.col;

            for (int i = 0; i < 4; i++) {
                int newrow = row + dr[i];
                int newcol = col + dc[i];
                if (newrow < n && newrow >= 0 && newcol < m && newcol >= 0 && visited[newrow][newcol] != 1 && grid[newrow][newcol] == '1') {
                    queue.add(new Coordinate(newrow, newcol));
                    visited[newrow][newcol] = 1;
                }
            }
        }
    }

}

class Coordinate {

    int row;
    int col;

    Coordinate(int row, int col) {
        this.row = row;
        this.col = col;
    }
}
