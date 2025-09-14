
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class NextSmallerToLeft {
    public static void main(String[] args) {
        int[] arr = new int[]{4, 5, 2, 10, 8}; // Input array
        List<Integer> result = nearestSmallerToLeft(arr); // Find the nearest smaller elements to the left
        System.out.println("Nearest smaller elements to the left are: " + result); // Print the result
    }
    public static List<Integer> nearestSmallerToLeft(int[] arr) {
        List<Integer> list = new ArrayList<>();
        Stack<Integer> stack = new Stack<>();

        for (int j = 0; j < arr.length; j++) {
            while (!stack.isEmpty() && stack.peek() >= arr[j]) {
                stack.pop();
            }

            if (stack.isEmpty()) {
                list.add(-1);
            } else {
                list.add(stack.peek());
            }

            stack.push(arr[j]);
        }
        return list;
    }
}
