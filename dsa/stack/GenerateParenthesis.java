
/**
 * Problem Description:
 * Given n pairs of parentheses, write a function to generate all combinations of well-formed parentheses.
 * 
 * Intuition:
 * The problem can be solved using backtracking. At each step, we can either add an open parenthesis '(' if we still have one left (openCount < n),
 * or a close parenthesis ')' if it won't lead to an invalid sequence (closeCount < openCount). We recursively build the string, ensuring at every step
 * that the number of closing parentheses does not exceed the number of opening parentheses, and that neither exceeds n.
 * 
 * Code Explanation:
 * - The `generateParenthesis` method initializes the result list and starts the recursive DFS.
 * - The `generateDfs` method performs the backtracking:
 *   - If the number of open or close parentheses exceeds n, or if closeCount exceeds openCount, it returns (invalid state).
 *   - If both openCount and closeCount reach n, a valid combination is found and added to the result.
 *   - Otherwise, it tries to add an open parenthesis and a close parenthesis recursively.
 * 
 * Time Complexity:
 * The time complexity is O(4^n / sqrt(n)), which is the Catalan number C_n, representing the number of valid combinations.
 */
import java.util.ArrayList;
import java.util.List;
class GenerateParenthesis {
    public List<String> generateParenthesis(int n) {
        List<String> result = new ArrayList<>();
        generateDfs(0,0,"",result,n);
        return result;
    }
    public void generateDfs(int openCount,int closeCount,String answer,List<String> result, int n){
        if(openCount > n || closeCount>n || openCount<closeCount){
            return;
        }
        if(openCount == n && closeCount == n){
            result.add(answer);
            return;
        }
        generateDfs(openCount+1,closeCount,answer+"(",result,n);
        generateDfs(openCount,closeCount+1,answer+")",result,n);

    }
}