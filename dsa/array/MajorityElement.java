class MajorityElement {

    public static void main(String args[]) {
        MajorityElement me = new MajorityElement();
        int[] nums = {3, 3, 4, 2, 4, 4, 2, 4, 4};
        System.out.println(me.majorityElement(nums)); // Output: 4
    }
    // Returns the majority element if present, otherwise -1
    public int majorityElement(int[] nums) {
        int candidate = findCandidateElement(nums); // Find a candidate for majority element
        int isMajority = verifyMajorityElement(nums, candidate); // Verify if candidate is actually majority
        if (isMajority == 1) {
            return candidate; // Return candidate if it is majority
        }
        return -1; // Return -1 if no majority element exists
    }

    // Finds a candidate for majority element using Boyer-Moore Voting Algorithm
    //Assume the first element is the candidate and count its occurrences
    //If the count becomes zero, update the candidate to the current element
    //This ensures that if a majority element exists, it will be the final candidate
    public static int findCandidateElement(int[] nums) {
        int candidate_Index = 0, count = 1;
        for (int i = 1; i < nums.length; i++) {
            if (nums[candidate_Index] == nums[i]) {
                count++; // Increment count if same as candidate
            } else {
                count--; // Decrement count if different
            }
            if (count == 0) {
                candidate_Index = i; // Update candidate index
                count = 1; // Reset count
            }
        }
        return nums[candidate_Index]; // Return candidate element
    }

    // Verifies if the candidate is actually the majority element
    public int verifyMajorityElement(int[] nums, int candidate) {
        int freq = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == candidate) {
                freq++; // Count occurrences of candidate
            }
        }
        if (freq > nums.length / 2) {
            return 1; // Candidate is majority
        } else {
            return 0; // Candidate is not majority
        }
    }
}