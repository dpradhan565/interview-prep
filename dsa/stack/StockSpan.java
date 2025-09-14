import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
/**
 * The StockSpan class provides a method to calculate the stock span for a given array of stock prices.
*Given an array price[] of size n, where price[i] is the price of a stock on day i, the task is to calculate the stock span for each day.
*The span of the stock’s price on a given day is defined as the maximum number of consecutive days just before the given day for which the price of the stock was less than or equal to its price on the given day.
 * 
 * Intuition:
 * The stock span for a day is defined as the maximum number of consecutive days (including the current day)
 * the stock price has been less than or equal to its price on the current day. This problem is related to 
 * the "Next Greater to Left" problem, where we use a stack to efficiently find the span for each day.
 * 
 * Approach:
 * - Use a stack to store pairs of stock prices and their indices.
 * - For each stock price in the array:
 *   - Pop elements from the stack while the top of the stack has a price less than the current price.
 *   - If the stack is empty, it means the current price is the highest so far, and its span is the entire range up to this day.
 *   - Otherwise, calculate the span as the difference between the current index and the index of the top element in the stack.
 *   - Push the current price and its index onto the stack.
 * - Store the calculated spans in a result list and return it.
 * 
 * Time Complexity:
 * - The algorithm runs in O(n) time, where n is the length of the input array.
 * - Each element is pushed and popped from the stack at most once.
 * 
 * Space Complexity:
 * - The space complexity is O(n) due to the stack used to store the pairs of stock prices and indices.
 */
public class StockSpan {

public static void main(String[] args) {
    int arr[] = {100, 80, 60, 70, 60, 75, 85};
    List<Integer> result = stockSpan(arr);
    System.out.println("Stock Span: " + result);
}
// Function to calculate the stock span
//Related to NextGreaterToLeft
 public static List<Integer> stockSpan(int arr[]){
	Stack<Pair> stack = new Stack();
	List<Integer> result = new ArrayList<>();
	for(int i=0;i<arr.length;i++){
		while(!stack.isEmpty() && stack.peek().getFirst() < arr[i]){
			stack.pop();
		}
		if(stack.isEmpty()){
			result.add(1);
		}else{
			result.add(i - stack.peek().getSecond());
		}
		stack.add(new Pair(arr[i],i));
	}
    return result;
	
}

}
class Pair{
	int first;
	int second;
	
	Pair(int first, int second){
		this.first = first;
		this.second = second;
	}
	public int getFirst(){
		return this.first;
	}
	public int getSecond(){
		return this.second;
	}
}
