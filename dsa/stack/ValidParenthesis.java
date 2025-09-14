
import java.util.Stack;

public class ValidParenthesis {

    public boolean isValid(String s) {
        Stack<Character> stack = new Stack();
        for (int i = 0; i < s.length(); i++) {
            Character val = s.charAt(i);
            if (val == '(' || val == '{' || val == '[') {
                stack.push(val);
            } else {
                if (!stack.isEmpty() && (stack.peek() == '(' && val == ')' || stack.peek() == '{' && val == '}' || stack.peek() == '[' && val == ']')) {
                    stack.pop();
                } else {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }
}
