
import java.util.HashSet;
import java.util.Set;

/**
 * Problem Statement:
 * Given an integer array `nums`, return true if any value appears at least twice in the array,
 * and return false if every element is distinct.
 *
 * Intuition:
 * To determine if there are any duplicates in the array, we can use a HashSet to keep track of the elements we have seen so far.
 * As we iterate through the array, we check if the current element is already in the HashSet.
 * If it is, we return true because we have found a duplicate.
 * If it is not, we add the element to the HashSet and continue.
 * If we finish iterating through the array without finding any duplicates, we return false.
 *
 * Time Complexity:
 * The time complexity of this approach is O(n), where n is the number of elements in the array.
 * This is because we are performing a constant-time operation (checking for existence and adding to the HashSet) for each element in the array.
 */
public class ContainsDuplicate {
    public static void main(String[] args){
        int[] nums = {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20};
        ContainsDuplicate cd = new ContainsDuplicate();
        System.out.println(cd.containsDuplicate(nums)); // false
        System.out.println(cd.containsDuplicateBruteForce(nums)); // false
    }
    public boolean containsDuplicate(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums) {
            if (set.contains(num)) {
                return true;
            }
            set.add(num);
        }
        return false;
    }

    public boolean containsDuplicateBruteForce(int[] nums){
        for(int i=0;i<nums.length-1;i++){
            for(int j=i+1;j<nums.length;j++){
                if(nums[i]==nums[j]){
                    return true;
                }
            }
        }
        return false;
    }
}