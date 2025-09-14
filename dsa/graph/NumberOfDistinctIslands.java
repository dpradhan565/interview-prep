import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class NumberOfDistinctIslands {

    public static void main(String[] args) {
        // Example graph represented as an adjacency list
        // Each index represents a node, and the array at that index contains its neighbors
        // For example, node 0 is connected to nodes 1 and 2
        int[][] graph = {
            {1, 1, 0, 0},
            {1, 0, 0, 1},
            {0, 0, 1, 1}
        };

        Set<List<Coordinate>> set = new HashSet();
        int n = graph.length;
        int m = graph[0].length;
        boolean[][] visited = new boolean[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (graph[i][j] == 1 && visited[i][j] != true) {
                    List<Coordinate> list = new ArrayList();
                    dfs(graph, visited, i, j, list,n,m);
                    set.add(list);
                }
            }
        }
        System.out.println("Number of distinct islands:" + set.size());
    }

    public static void dfs(int[][] graph, boolean[][] visited, int i, int j, List<Coordinate> list, int n, int m) {
        visited[i][j] = true;
        list.add(new Coordinate(i, j));
        int[] dr = {0, -1, 0, +1};
        int[] dc = {-1, 0, +1, 0};
        for (int k = 0; k < 4; k++) {
            int newRow = i + dr[k];
            int newCol = j + dc[k];
            if (newRow >= 0 && newRow < n && newCol >= 0 && newCol < m && visited[newRow][newCol] != true && graph[newRow][newCol] == 1) {
                dfs(graph, visited, newRow, newCol, list, n, m);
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
