package com.interview.qa.dsa.recursion;

import java.util.Stack;

class DeleteMidInStack {

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();
        // Push elements onto the stack
        stack.push(1);
        stack.push(2);
        stack.push(3);
        stack.push(4);
        stack.push(5);
        
        // Calculate the middle position (1-based index)
        int mid = stack.size() / 2 + 1;
        
        // Delete the middle element
        deleteMid(stack, mid);
        
        // Print the remaining elements in the stack
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");
        }
    }

    public static void deleteMid(Stack<Integer> stack, int mid) {
        // Base case: if mid is 1, remove the top element
        if (mid == 1) {
            stack.pop();
            return;
        }
        
        // Store the top element and remove it
        int temp = stack.peek();
        stack.pop();
        
        // Recursive call to delete the next middle element
        deleteMid(stack, mid - 1);
        
        // Push the stored element back onto the stack
        stack.push(temp);
    }
}
