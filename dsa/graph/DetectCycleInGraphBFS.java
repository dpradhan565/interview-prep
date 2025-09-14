import java.util.LinkedList;
import java.util.Queue;

class DetectCycleInGraphBFS {
    
    public static void main(String[] args){
                // Example graph represented as an adjacency list
                // Each index represents a node, and the array at that index contains its neighbors
                // For example, node 0 is connected to nodes 1 and 2
                DetectCycleInGraphBFS obj = new DetectCycleInGraphBFS();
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
                    visited[i] = true;
                       // Check for cycle using BFS
                       if(obj.detectCycle( graph,  i,  visited)){
                           hasCycle = true; 
                           break;
                       }
                   }
               }
               System.out.println("Has cycle:"+hasCycle);
       }

    public  boolean detectCycle(int[][] graph, int start, boolean[] visited){
        Queue<Node> queue = new LinkedList();
        queue.add(new Node(start, -1));
        while(!queue.isEmpty()){
            Node current = queue.poll();
            int node = current.node;
            int parentNode = current.parentNode;
            for(int neighbor : graph[node]){
                if(!visited[neighbor]){
                    visited[neighbor] = true;
                    queue.add(new Node(neighbor,node));
                }else if(neighbor != parentNode){
                    return true;
                }
            }
        }
        return false;
        
    }


}

class Node {
    int node;
    int parentNode;

    Node(int node, int parentNode) {
        this.node = node;
        this.parentNode = parentNode;
    }
}
