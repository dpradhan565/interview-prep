
class DetectCycleInGraphDFS {
    
    public static void main(String[] args){
                // Example graph represented as an adjacency list
                // Each index represents a node, and the array at that index contains its neighbors
                // For example, node 0 is connected to nodes 1 and 2
                DetectCycleInGraphDFS obj = new DetectCycleInGraphDFS();
        int[][] graph = {
                   {1, 2},
                   {0, 2},
                   {0, 1, 3},
                   {2, 4},
                   {3}
               };
               boolean hasCycle = false;
               int n = graph.length;
               boolean[] visited = new boolean[n];
               for(int i=0;i<n;i++){
                   if(!visited[i]){
                       // Check for cycle using BFS
                       if(obj.detectCycleDFS( graph,  i, -1, visited)){
                           hasCycle = true; 
                           break;
                       }
                   }
               }
               System.out.println("Has cycle:"+hasCycle);
       }

    public  boolean detectCycleDFS(int[][] graph, int node,int parentNode, boolean[] visited){
			visited[node] = true;
            for(int neighbor : graph[node]){
                if(!visited[neighbor]){
                    if(detectCycleDFS(graph,  neighbor, node, visited) == true){
						return true;
					}
                }else if(neighbor != parentNode){
                    return true;
                }
            }
        return false;
        
    }


}


