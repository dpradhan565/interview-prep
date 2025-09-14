
import java.util.ArrayList;
import java.util.List;

public class DepthFirstSearch {

    public static void main(String[] args) {
        int n = 5; // number of nodes
        int m = 4; // number of edges
        int[][] edges = {
            {1, 2},
            {2, 3},
            {3, 4},
            {4, 5}
        };
        List<Integer>[] adjanceyList = adjanceyList(n, m, edges);
        boolean[] visited = new boolean[adjanceyList.length];
        List<Integer> dfsResult = new ArrayList();
        dfs(adjanceyList, 5, visited, dfsResult); // Start BFS from node 1
        System.out.println("DFS Traversal: " + dfsResult);
    }

    public static void dfs(List<Integer>[] adjanceyList, int v, boolean[] visited, List<Integer> dfsResult) {
        visited[v] = true;
        dfsResult.add(v);
        // for each adjacent node of current node
        // It will run for total degrees(2E) of all nodes
        for (Integer i : adjanceyList[v]) {
            // for each adjacent node of current node
            if (!visited[i]) {
                dfs(adjanceyList, i, visited, dfsResult);
            }
        }
    }

    public static List[] adjanceyList(int n, int m, int[][] edges) {
        // n is number of nodes
        // m is number of edges
        //matrix edges, containing edges
        List<Integer>[] adjanceyList = new ArrayList[n + 1];// assuming nodes start from 1, graph is 1 indexed
        //Initialize the adjacency list
        for (int i = 0; i <= n; i++) {
            adjanceyList[i] = new ArrayList<>();
        }
        for (int i = 0; i < m; i++) { // for each edge intersection put 1
            int u = edges[i][0];
            int v = edges[i][1];
            adjanceyList[u].add(v);
            adjanceyList[v].add(u);
        }
        return adjanceyList;
    }
}
