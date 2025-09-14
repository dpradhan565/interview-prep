
/**
 * Problem Description:
 * --------------------
 * Design a stack that supports push, pop, top, and retrieving the minimum element in constant time.
 * Implement the MinStack class:
 *   - MinStack() initializes the stack object.
 *   - void push(int val) pushes the element val onto the stack.
 *   - void pop() removes the element on the top of the stack.
 *   - int top() gets the top element of the stack.
 *   - int getMin() retrieves the minimum element in the stack.
 *
 * Intuition:
 * ----------
 * To achieve constant time retrieval of the minimum element, use two stacks:
 *   1. The main stack to store all values.
 *   2. An auxiliary stack (minStack) to keep track of the minimum value at each level of the main stack.
 * When pushing a value, also push the minimum of the new value and the current minimum onto minStack.
 * When popping, pop from both stacks. The top of minStack always contains the current minimum.
 *
 * Code:
 * -----
 * The implementation uses two Stack<Integer> objects. All operations (push, pop, top, getMin) are implemented in O(1) time.
 *
 * Time Complexity:
 * ----------------
 * - push(int val):    O(1)
 * - pop():            O(1)
 * - top():            O(1)
 * - getMin():         O(1)
 */
import  java.util.*;
class MinStack {
 
    Stack<Integer> stack = new Stack();
    Stack<Integer> minStack = new Stack();  
    public MinStack() {
        
    }
    
    public void push(int val) {
        stack.push(val);
        if(minStack.isEmpty()||val < minStack.peek()){
            minStack.push(val);
        }else{
            minStack.push(minStack.peek());
        }
    }
    
    public void pop() {
        if(!stack.isEmpty()){
            stack.pop();
            minStack.pop();
        }

    }
    
    public int top() {
        if(!stack.isEmpty()){
           return stack.peek();
        }
        return -1;
    }
    
    public int getMin() {
        if(!minStack.isEmpty()){
           return minStack.peek();
        }
        return -1;
    }
}

/**
 * Your MinStack object will be instantiated and called as such:
 * MinStack obj = new MinStack();
 * obj.push(val);
 * obj.pop();
 * int param_3 = obj.top();
 * int param_4 = obj.getMin();
 */