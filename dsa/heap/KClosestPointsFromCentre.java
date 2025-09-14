import java.util.PriorityQueue;


class KClosestPointsFromCentre{

    // Problem Statement:
    // Given an array of points in a 2D plane, find the k closest points to the origin (0, 0).
    // The distance between two points (x1, y1) and (x2, y2) is calculated using the Euclidean distance formula.
    // You need to return the k closest points in the array to the origin.

    // Intuition to Solve the Problem:
    // 1. Use a max heap (priority queue) to keep track of the k closest points to the origin.
    // 2. Calculate the distance of each point from the origin using the Euclidean distance formula.
    // 3. Add each point to the max heap. If the size of the heap exceeds k, remove the point with the largest distance.
    // 4. After processing all points, the heap will contain the k closest points to the origin.
    // 5. Extract the points from the heap and return them as the result.

    public static class Pair<K,V> {
    private final K xValue;
    private final V yValue;

    public Pair(K xValue, V yValue) {
        this.xValue = xValue;
        this.yValue = yValue;
    }

    public K getxValue() {
        return xValue;
    }
    public V getyValue() {
        return yValue;
    }
}

    // Method to find k closest elements to x in the array, Max HEap
    public static int[][] findKClosest(int[][] arr, int k) {
        PriorityQueue<Pair<Integer, Integer>> queue = new PriorityQueue<>((firstPoint, secondPoint) -> {
            int dist1 = firstPoint.getxValue() * firstPoint.getxValue() + firstPoint.getyValue() * firstPoint.getyValue();
            int dist2 = secondPoint.getxValue() * secondPoint.getxValue() + secondPoint.getyValue() * secondPoint.getyValue();
            return Integer.compare(dist2, dist1);
        });

        for (int[] point : arr) {
            queue.add(new Pair<>(point[0], point[1]));
            if (queue.size() > k) {
                queue.poll();
            }
        }

        int[][] result = new int[k][2];
        for (int i = 0; i < k; i++) {
            Pair<Integer, Integer> pair = queue.poll();
            result[i][0] = pair.getxValue();
            result[i][1] = pair.getyValue();
        }    
        return result;
    }

    public static void main(String[] args) {
        int arr[][] = new int[][]{{5, 6}, {7, 8}, {3,9}}; // Input array
        int k = 2; // Number of closest elements to find
        int[][] result = findKClosest(arr, k); // Find k closest elements
        for(int i=0,j=0;i<k;i++,j++){
            System.out.println("K closest elements to x are: " +result[i][0]+","+ result[i][1]); // Print the result
        }
       
    }
}