import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/**
 * The ThreeSum class provides methods to find all unique triplets in an array that sum up to a given target.
 * 
 * <p>Description:</p>
 * The `threeSum` method takes an integer array and a target sum as input and returns a list of unique triplets
 * that add up to the target sum. It uses three different approaches: brute force, brute force with optimization,
 * and the two-pointer technique.
 * 
 * <p>Intuition:</p>
 * The brute force approach checks all possible triplets using three nested loops. The optimized brute force approach
 * uses a HashSet to store previously seen elements, reducing the number of iterations. The two-pointer technique
 * sorts the array and uses two pointers to find pairs that complement the current element to reach the target sum.
 * 
 * <p>Time Complexity:</p>
 * The time complexity of the brute force approach is O(N^3), where N is the number of elements in the array.
 * The optimized brute force approach has a time complexity of O(N^2), and the two-pointer technique also has
 * a time complexity of O(N^2).
 */
class ThreeSum {
public static void main(String[] args){
    int[] arr = {-1, 0, 1, 2, -1, -4};
    int target = 0;
	List<List<Integer>> result = threeSumBruteForce(arr, target);
    System.out.println("Brute Force Result: " + result);
    List<List<Integer>> resultBetter = threeSumBruteForceBetter(arr, target);
    System.out.println("Brute Force Better Result: " + resultBetter);
    List<List<Integer>> resultTwoPointers = threeSumTwoPointers(arr, target);
    System.out.println("Two Pointers Result: " + resultTwoPointers);

}

 static List<List<Integer>> threeSumBruteForce(int[] arr, int target) {
	 Set<List<Integer>> set = new HashSet<>();
	 for(int i=0;i<arr.length;i++){
		 for(int j=i+1;j< arr.length;j++){
			 for(int k = j+1; k< arr.length;k++){
				 if(arr[i]+arr[j]+arr[k] == target){
					 List<Integer> list = new ArrayList<>();
					 list.add( arr[i]);
					 list.add( arr[j]);
					 list.add( arr[k]);
					 list.sort((a,b) -> a-b);
					 set.add(list);
				 }
			 }
		 }
	 }
	 return   new ArrayList<>(set);
 }
   public static List<List<Integer>> threeSumBruteForceBetter(int[] arr, int target) {
	 Set<List<Integer>> resultSet = new HashSet<>();
	 for(int i=0;i<arr.length;i++){
		 Set<Integer> set = new HashSet<>();// add values of inner loop(j) which is moving in the set
		 for(int j=i+1;j< arr.length;j++){
			int third = target - (arr[i]+arr[j]);
				 if(set.contains((Integer)third)){
					 List<Integer> list = new ArrayList<>();
					 list.add( arr[i]);
					 list.add( arr[j]);
					 list.add( third);
					 list.sort((a,b) -> a-b);
					 resultSet.add(list);
				 }
                    set.add(arr[j]);
			 
		 }
	 }
	 return   new ArrayList<>(resultSet);
 }
 // Time Complexity: O(N^2) where N is the number of elements in the array.
 // Space Complexity: O(1) for the result list, ignoring the input array.
public static List<List<Integer>> threeSumTwoPointers(int[] arr, int target) {
	List<List<Integer>> resultList = new ArrayList<>();
	Arrays.sort(arr);
	for (int i = 0; i < arr.length - 2; i++) {
		if (i > 0 && arr[i] == arr[i - 1]) {
			continue; // Skip duplicates for the first element
		}
		int j = i + 1;
		int k = arr.length - 1;
		while (j < k) {
			int sum = arr[i] + arr[j] + arr[k];
			if (sum == target) {
				List<Integer> list = new ArrayList<>();
				list.add(arr[i]);
				list.add(arr[j]);
				list.add(arr[k]);
				resultList.add(list);
				j++;
				k--;
				while (j < k && arr[j] == arr[j - 1]) {
					j++; // Skip duplicates for the second element
				}
				while (j < k && arr[k] == arr[k + 1]) {
					k--; // Skip duplicates for the third element
				}
			} else if (sum < target) {
				j++;
			} else {
				k--;
			}
		}
	}
	return resultList;
}

}