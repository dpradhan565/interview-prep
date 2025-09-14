import java.util.Stack;

public class SortStack {

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();
        // Adding elements to the stack
        stack.push(1);
        stack.push(4);
        stack.push(2);

        // Sorting the stack
        sortStack(stack);

        // Printing the sorted stack
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");
        }
    }

    // Recursive method to sort the stack
    public static void sortStack(Stack<Integer> stack) {
        if (!stack.isEmpty()) {
            // Remove the top element
            int top = stack.pop();
            // Sort the remaining stack
            sortStack(stack);
            // Insert the removed element back in sorted order
            insertSorted(stack, top);
        }
    }

    // Recursive method to insert an element into the sorted part of the stack
    public static void insertSorted(Stack<Integer> stack, int element) {
        // If stack is empty or top of stack is greater than or equal to element
        if (stack.isEmpty() || stack.peek() <= element) {
            stack.push(element);
        } else {
            // Remove the top element
            int top = stack.pop();
            // Insert the element into the sorted stack
            insertSorted(stack, element);
            // Push the removed element back to the stack
            stack.push(top);
        }
    }
}
