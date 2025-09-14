public class GraphAdjacencyMatrix {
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
        int[][] graph = adjanceyMatrix(n, m, edges);
        for(int i=1;i<=n;i++){
            for(int j=1;j<=n;j++){
                System.out.print(graph[i][j] + " ");
            }
            System.out.println();
        }
		
	}
	public static int[][] adjanceyMatrix(int n, int m, int[][] edges){
		// n is number of nodes
		// m is number of edges
		//matrix edges, containing edges
		int[][] graph = new int[n+1][n+1];// assuming nodes start from 1, graph is 1 indexed
		for(int i=0;i<m;i++){ // for each edge intersection put 1
			int u = edges[i][0];
			int v = edges[i][1];
			graph[u][v] = 1;
			graph[v][u] = 1;
		}
		return graph;
	}
}