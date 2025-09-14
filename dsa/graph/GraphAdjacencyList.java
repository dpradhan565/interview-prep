import java.util.ArrayList;
import java.util.List;
public class GraphAdjacencyList {
	//input to create a graph
	public static void main(String[] args){
        int n = 5; // number of nodes
        int m = 4; // number of edges
        int[][] edges = {
            {1, 2},
            {2, 3},
            {3, 4},
            {4, 5}
        };
        List[] graph = adjanceyList(n, m, edges);
        for(int i=1;i<=n;i++){
                System.out.println(i +"-> "+graph[i]);
        }
		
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