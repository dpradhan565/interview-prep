/**
 * Problem Statement:
 * Given a sorted array of integers `arr` and a target integer `target`, 
 * find the indices of two numbers in the array such that their sum equals the target.
 * The function should return the indices as a 0-based array `[index1, index2]`.
 * If no such pair exists, return `null`.
 * 
 * Assumptions:
 * - The input array is sorted in ascending order.
 * - There is exactly one solution, or no solution exists.
 * - The same element cannot be used twice.
 * 
 * Intuition:
 * - Since the array is sorted, we can use the two-pointer technique to efficiently find the pair.
 * - Start with two pointers: one at the beginning (`left`) and one at the end (`right`) of the array.
 * - Calculate the sum of the elements at these two pointers:
 *   - If the sum is less than the target, increment the `left` pointer to increase the sum.
 *   - If the sum is greater than the target, decrement the `right` pointer to decrease the sum.
 *   - If the sum equals the target, return the indices of the two pointers.
 * - If the pointers cross without finding a solution, return `null`.
 * 
 * Time Complexity:
 * - The algorithm runs in O(n) time, where `n` is the length of the array.
 * - This is because each element is visited at most once by either the `left` or `right` pointer.
 * 
 * Space Complexity:
 * - The algorithm uses O(1) additional space, as it only uses a constant amount of extra memory.
 */
class TwoSumSortedArray{
    public static void main(String[] args){
        int[] arr = {1, 2, 3, 4, 5};
        int target = 6;
        int[] result = twoSum(arr, target);
        if(result != null){
            System.out.println("Indices: " + result[0] + ", " + result[1]);
        } else {
            System.out.println("No two sum solution found.");
        }
    }
    public static int[] twoSum(int[] arr, int target){
        int left = 0;
		int right = arr.length-1;
		while(left < right){
			int sum = arr[left]+arr[right];
			if(sum < target){
				left++;
			}else if(sum > target){
				right--;
			}else{
				return new int[]{left,right};
			}
				
		}
		return null;
    }
}