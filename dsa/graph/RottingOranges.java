import java.util.LinkedList;
import java.util.Queue;

class RottingOranges {

    // BFS, to find the time taken to rot all oranges in the grid, in a level order manner.
    // Problem Statement:
    // Given a grid of size m x n, where each cell can be:
    // 0 - empty cell
    // 1 - fresh orange
    // 2 - rotten orange
    // Every minute, any fresh orange that is adjacent (4-directionally) to a rotten orange becomes rotten.
    // Return the minimum number of minutes that must elapse until no cell has a fresh orange.
    // Time Complexity: O(N*M)
    // Space Complexity: O(N*M)
    // where N is the number of rows and M is the number of columns in the grid.
    public static void main(String[] args) {
        int[][] grid = {
            {2, 1, 1},
            {1, 1, 0},
            {0, 1, 1}
        };
        RottingOranges rottingOranges = new RottingOranges();
        int result = rottingOranges.orangesRotting(grid);
        System.out.println("Time taken to rot all oranges: " + result);
    }
    public int orangesRotting(int[][] grid) {
        int cntFresh = 0;
        int n = grid.length;
        int m = grid[0].length;
        Queue<Pair> queue = new LinkedList<>();
        int[][] visited = new int[n][m];
        for(int i=0;i<n;i++){
            for(int j=0;j<m;j++){
                if(grid[i][j] == 2){
                    queue.add(new Pair(i,j,0));
                    visited[i][j] = 2;
                } else {
                    visited[i][j] = 0;
                }
                if(grid[i][j] == 1)
                    cntFresh++;
            }
        }
        if(cntFresh == 0){
            return 0;
        }
        int time = 0;
        int[] dr = {0,-1,0,+1};
        int[] dc = {-1,0,+1,0};
        int cnt = 0;
        while(!queue.isEmpty()){
            Pair p = queue.poll();
            int r = p.row;
            int c = p.col;
            int t = p.t;
            time = Math.max(t,time);
            for(int i=0;i<4;i++){
                int nrow = r + dr[i];
                int ncol = c + dc[i];
                if(nrow >= 0 && nrow<n && ncol >= 0 && ncol < m && visited[nrow][ncol] != 2 && grid[nrow][ncol] == 1 ){
                    queue.add(new Pair(nrow,ncol,t+1));
                        visited[nrow][ncol] = 2;
                    cnt++;
                }
            }
        }
        if(cntFresh != cnt){
            return -1;
        }
       return time;     
    }

}
class Pair{
int row;
int col;
int t;
Pair(int row,int col,int t){
    this.row = row;
    this.col = col;
    this.t = t;
}

}