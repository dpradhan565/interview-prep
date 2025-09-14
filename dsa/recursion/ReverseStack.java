import java.util.Stack;

class ReverseStack {

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();
        // Push elements onto the stack
        stack.push(1);
        stack.push(2);
        stack.push(3);
        
        // Reverse the stack
        reverse(stack);
        
        // Print the remaining elements in the stack    
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");
        }
    }

    // Function to reverse the stack
    private static void reverse(Stack<Integer> stack) {
        // Base case: if stack has only one element, return
        if (stack.size() == 1) {
            return;
        }
        // Remove the top element
        int temp = stack.peek();
        stack.pop();
        // Recursively reverse the remaining stack
        reverse(stack);
        // Insert the removed element at the bottom of the stack
        insert(stack, temp);
    }

    // Function to insert an element at the bottom of the stack
    private static void insert(Stack<Integer> stack, int element) {
        // Base case: if stack is empty, push the element
        if (stack.isEmpty()) {
            stack.push(element);
            return;
        }
        // Remove the top element
        int temp = stack.peek();
        stack.pop();
        // Recursively insert the element at the bottom
        insert(stack, element);
        // Push the removed element back onto the stack
        stack.push(temp);
    }

}
