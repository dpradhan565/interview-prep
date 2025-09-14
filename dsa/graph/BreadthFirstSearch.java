
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BreadthFirstSearch {
    
public static void main(String[] args) {
        int n = 5; // number of nodes
        int m = 4; // number of edges
        int[][] edges = {
            {1, 2},
            {2, 3},
            {3, 4},
            {4, 5}
        };
        List<Integer>[] graph = adjanceyList(n, m, edges);
        List<Integer> bfsResult = bfs(graph, 5); // Start BFS from node 1
        System.out.println("BFS Traversal: " + bfsResult);
    }

public static List<Integer> bfs(List<Integer>[] graph, int v) {
    // Track visited vertices
    boolean[] visited = new boolean[graph.length];

    // List to store BFS traversal result
    List<Integer> bfs = new ArrayList<>();

    // Queue for BFS traversal
    Queue<Integer> queue = new LinkedList<>();

    // Start BFS from vertex v
    queue.add(v);
    visited[v] = true;

    while (!queue.isEmpty()) {
        // Remove the front vertex from the queue
        int currentVertex = queue.poll();

        // Add it to the BFS result
        bfs.add(currentVertex);

        // Traverse all adjacent vertices
        for (int neighbor : graph[currentVertex]) {
            if (!visited[neighbor]) {
                queue.add(neighbor);
                visited[neighbor] = true; // Mark as visited when enqueued
            }
        }
    }

    return bfs;
}


public static List[] adjanceyList(int n, int m, int[][] edges){
		// n is number of nodes
		// m is number of edges
		//matrix edges, containing edges
		List<Integer>[] graph = new ArrayList[n+1];// assuming nodes start from 1, graph is 1 indexed
        //Initialize the adjacency list
        for(int i=0;i<=n;i++){
            graph[i] = new ArrayList<>();
        }
		for(int i=0;i<m;i++){ // for each edge intersection put 1
			int u = edges[i][0];
			int v = edges[i][1];
			graph[u].add(v);
			graph[v].add(u);
		}
		return graph;
	}
}