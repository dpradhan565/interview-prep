
/**
 * Problem Description:
 * This class provides a method to evaluate the value of an arithmetic expression in Reverse Polish Notation (RPN).
 * Valid operators are +, -, *, and /. Each operand may be an integer or another expression.
 * Division between two integers should truncate toward zero.
 * The input is given as an array of strings, where each string is either an operator or an operand.
 *
 * Intuition:
 * The algorithm uses a stack to evaluate the RPN expression.
 * - When an operand (number) is encountered, it is pushed onto the stack.
 * - When an operator is encountered, the top two operands are popped from the stack, the operation is performed,
 *   and the result is pushed back onto the stack.
 * - This process continues until all tokens are processed, and the final result is the only value left in the stack.
 *
 * Code:
 * The method iterates through the tokens array, checks if the token is an operator or operand,
 * and performs the corresponding stack operations as described above.
 *
 * Time Complexity:
 * O(n), where n is the number of tokens in the input array.
 * Each token is processed exactly once.
 */
import java.util.Stack;

class EvaluateReversePolishNotation {
    public int evalRPN(String[] tokens) {
        Stack<Integer> stack = new Stack();
        String choice="";
        int x,y;
        int result =0;
        for(String token:tokens){
            if(!token.equals("+") && !token.equals("-") && !token.equals("*") && !token.equals("/")){
                stack.push(Integer.parseInt(token));
                continue;
            }else{
                choice = token;
            }
             x = stack.pop();
             y = stack.pop();
            switch(choice){
                case "+":
                        result = x+y;
                        stack.push(result);
                        break;
                case "-":
                         result = y-x;
                        stack.push(result);
                        break;
                case "*":
                         result = x*y;
                        stack.push(result);
                        break;
                case "/":
                        result = y/x;
                        stack.push(result);
                        break;
            }
        }
        return stack.pop();
    }
}