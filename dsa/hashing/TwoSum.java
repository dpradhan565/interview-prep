
import java.util.HashMap;
import java.util.Map;

/**
 * Problem Statement: Given an array of integers and a target integer, find two
 * distinct indices in the array such that the integers at those indices add up
 * to the target integer. If such a pair exists, print the indices. If no such
 * pair exists, print a message indicating that no such pair was found.
 *
 * Intuition: The problem can be efficiently solved using a hash map to store
 * the integers and their corresponding indices as we iterate through the array.
 * For each integer in the array, we calculate its complement (target - current
 * integer) and check if this complement is already in the hash map. If it is,
 * we have found a pair of indices whose values add up to the target. If not, we
 * add the current integer and its index to the hash map and continue.
 *
 * Time Complexity: The time complexity of this approach is O(n), where n is the
 * number of elements in the array. This is because we only need to iterate
 * through the array once, and hash map operations (insertion and lookup) are
 * O(1) on average.
 */
class TwoSum {

    public static void main(String[] args) {
        int target = 14;
        int arr[] = {2, 6, 4, 8, 10, 12};
        int n = arr.length;
        findTwoSum(arr, n, target);
        findTwoSumBruteForce(arr, n, target);
    }



    private static void findTwoSum(int[] arr, int n, int target) {
        if(arr.length<2)
		       System.out.println("arr size is less than 2");
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < arr.length; i++) {
            int complement = target - arr[i];
            if (map.containsKey(complement)) {
                System.out.println("Two Sum found at index " + map.get(complement) + " and " + i);
                return;
            }
            map.put(arr[i], i);
        }
        System.out.println("No Two Sum found");
    }

    private static void findTwoSumBruteForce(int[] arr, int n, int target) {
        if(arr.length<2)
		       System.out.println("arr size is less than 2");
        for (int i = 0; i < arr.length; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[i] + arr[j] == target) {
                    System.out.println("Two Sum found at index " + i + " and " + j);
                    return;
                }
            }
        }
        System.out.println("No Two Sum found");
    }
}
