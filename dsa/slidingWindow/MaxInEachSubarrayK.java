import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

class MaxInEachSubarrayK {
    public static List<Integer> maxSlidingWindow(int[] nums, int k) {
        List<Integer> result = new ArrayList<>();
        Deque<Integer> deque = new ArrayDeque<>();
        int i = 0, j = 0;

        while (j < nums.length) {
            // Remove elements smaller than the current from the back of the deque
            while (!deque.isEmpty() && nums[deque.peekLast()] < nums[j]) {
                deque.pollLast();
            }

            // Add current index to the deque
            deque.add(j);

            // If window size is less than k, just move j forward
            if (j - i + 1 < k) {
                j++;
            }
            // When window size hits k
            else if (j - i + 1 == k) {
                // The front of the deque is the index of the maximum element
                result.add(nums[deque.peekFirst()]);

                // Remove the element going out of the window
                if (deque.peekFirst() == i) {
                    deque.pollFirst();
                }

                // Slide the window
                i++;
                j++;
            }
        }

        return result;
    }

    public static void main(String[] args) {
        int[] arr = {1, 3, -1, -3, 5, 3, 6, 7};
        int k = 3;
        List<Integer> result = maxSlidingWindow(arr, k);
        System.out.println("Max in each subarray of size " + k + " is: " + result);
    }
}
