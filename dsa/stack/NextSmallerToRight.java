import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class NextSmallerToRight {
    public static void main(String[] args) {
        int[] arr = new int[]{4, 5, 2, 10, 8}; // Input array
        List<Integer> result = nearestSmallerToRight(arr); // Find the nearest smaller elements to the right
        System.out.println("Nearest smaller elements to the right are: " + result); // Print the result
    }
    public static List<Integer> nearestSmallerToRight(int[] arr) {
        List<Integer> list = new ArrayList<>();
        Stack<Integer> stack = new Stack<>();

        for (int j = arr.length - 1; j >= 0; j--) {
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

        Collections.reverse(list);
        return list;
    }
}
