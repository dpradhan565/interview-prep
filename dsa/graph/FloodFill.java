class FllodFill {

    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int[][] ans = image;
        int n = image.length;
        int m = image[0].length;
        return dfs(image, sr, sc,color, ans, n, m);
    }
    public int[][] dfs(int[][] image, int sr, int sc, int color, int[][] ans,int n, int m){
        int oldColor = image[sr][sc];
        ans[sr][sc] = color;
        int dr[] = {0,-1,0,+1};
        int dc[] = {-1,0,+1,0};
        for(int i=0;i<4;i++){
            int newRow = sr+dr[i];
            int newCol = sc+dc[i];
            if(newRow<n && newRow>= 0 && newCol < m && newCol >= 0 && image[newRow][newCol] == oldColor && ans[newRow][newCol] != color ){
                dfs(image, newRow, newCol,color, ans, n, m);
            }
        }
        return ans;

    }
}