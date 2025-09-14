import java.util.Stack;

/**
 * The MaximumAreaHistogram class provides a solution to find the maximum rectangular area
 * in a histogram. The histogram is represented as an array of integers where each element
 * represents the height of a bar, and the width of each bar is assumed to be 1.
 *
 * Intuition:
 * - To calculate the maximum area of a rectangle in the histogram, we need to determine
 *   the width of the rectangle for each bar. The width is determined by finding the nearest
 *   smaller element (NSE) to the left and right of each bar.
 * - The width for a bar at index `k` is calculated as:
 *   `width = right[k] - left[k] - 1`
 *   where `left[k]` is the index of the nearest smaller element to the left,
 *   and `right[k]` is the index of the nearest smaller element to the right.
 * - The area for each bar is then calculated as:
 *   `area = height[k] * width`
 * - The maximum area is updated as we iterate through all the bars.
 *
 * Functions:
 * - `findMaxAreaInHistogram(int arr[])`: Calculates the maximum area in the histogram.
 * - `NSL(int arr[])`: Finds the indices of the nearest smaller elements to the left for each bar.
 * - `NSR(int arr[])`: Finds the indices of the nearest smaller elements to the right for each bar.
 *
 * Time Complexity:
 * - The time complexity of the solution is O(n), where `n` is the number of bars in the histogram.
 *   This is because each bar is pushed and popped from the stack at most once in both NSL and NSR functions.
 *
 * Space Complexity:
 * - The space complexity is O(n) due to the use of stacks and arrays to store the nearest smaller
 *   element indices for both left and right.
 */
public class MaximumAreaHistogram {
public static void main(String[] args) {
    int arr[] = {2,1,5,6,2,3};
    System.out.println("Maximum area in histogram is: " + findMaxAreaInHistogram(arr));
}
// Function to find the maximum area in a histogram
    public static int findMaxAreaInHistogram(int arr[]){
	int max = Integer.MIN_VALUE;
	int left[] = NSL(arr);
	int right[] = NSR(arr);
	for(int k=0;k<arr.length;k++){
		int width = right[k]-left[k]-1;
		max = Math.max(arr[k]*width,max);
	}
	return max;
}



public static int[] NSL(int arr[]){
	 int[] left = new int[arr.length];
	Stack<Integer> stack = new Stack<>();
	for(int i=0;i<arr.length;i++){
		while(!stack.isEmpty() && arr[stack.peek()]>=arr[i]){
			stack.pop();
		}
		if(stack.isEmpty()){
			left[i] = -1;
		} else {
			left[i] = stack.peek();
		}
		stack.add(i);
	}
	return left;
}

public static int[] NSR(int arr[]){
	int[] right = new int[arr.length];
	Stack<Integer> stack = new Stack<>();
	for(int j=arr.length-1;j>=0;j--){
		while(!stack.isEmpty() && arr[stack.peek()] >= arr[j]){
			stack.pop();
		}
		if(stack.isEmpty()){
			right[j] = arr.length;
		} else {
			right[j] = stack.peek();
		}
		stack.add(j);
	}
	return right;
	
}
}
