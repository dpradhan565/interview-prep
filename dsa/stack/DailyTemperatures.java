
/**
 * Problem Description:
 * Given a list of daily temperatures, return a list such that, for each day in the input, 
 * tells you how many days you would have to wait until a warmer temperature. 
 * If there is no future day for which this is possible, put 0 instead.
 * 
 * Intuition:
 * The problem is to find, for each day, the number of days until a warmer temperature occurs.
 * This can be efficiently solved using a monotonic stack. We traverse the temperature array from right to left,
 * maintaining a stack of pairs (temperature, index) such that the stack is always in decreasing order of temperature.
 * For each day, we pop from the stack until we find a warmer temperature or the stack becomes empty.
 * The difference in indices gives the number of days to wait.
 * 
 * Code:
 * - Iterate from the end of the temperatures array to the start.
 * - Use a stack to keep track of temperatures and their indices.
 * - For each temperature, pop elements from the stack until a warmer temperature is found.
 * - If the stack is empty, set the result to 0; otherwise, set it to the difference in indices.
 * - Push the current temperature and index onto the stack.
 * 
 * Time Complexity:
 * O(n), where n is the number of days (length of the temperatures array).
 * Each temperature is pushed and popped from the stack at most once.
 */
import java.util.Stack;
class DailyTemperatures {
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] list = new int[n];
        //nearest greater to right
        Stack<Pair> stack = new Stack();
        for(int j=n-1;j>=0;j-- ){
            while(!stack.isEmpty() && stack.peek().getVal()<=temperatures[j]){
                stack.pop();
            }
            if(stack.isEmpty()){
                list[j]=0;
            }else{
                list[j] = stack.peek().getIndex()-j;
            }
            stack.push(new Pair(temperatures[j],j));
        }
        return list;
        
    }
}
class Pair{
    int val;
    int index;
    Pair(int val,int index){
        this.val=val;
        this.index=index;
    }
    public int getVal(){
        return val;
    }
    public int getIndex(){
        return index;
    }

}