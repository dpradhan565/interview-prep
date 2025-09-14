
import java.util.Arrays;

/**
 * Problem Description:
 * Koko loves to eat bananas. There are 'n' piles of bananas, the i-th pile has piles[i] bananas.
 * She has 'h' hours to eat all the bananas. Each hour, she chooses a pile and eats up to 'k' bananas from that pile.
 * If the pile has less than 'k' bananas, she eats all of them and doesn't eat more bananas that hour.
 * Find the minimum integer 'k' such that Koko can eat all the bananas within 'h' hours.
 *
 * Intuition:
 * - The minimum eating speed per hour is 1, and the maximum is the largest pile size.
 * - The problem can be solved using binary search on the possible eating speeds.
 * - For each candidate speed 'k', we check if Koko can finish all piles within 'h' hours.
 * - The check is done by summing up the hours needed for each pile: (pile + k - 1) / k.
 * - We search for the smallest 'k' that satisfies the condition.
 *
 * Code:
 * - The main method minEatingSpeed uses binary search to find the minimum valid eating speed.
 * - The helper method isValid checks if a given speed allows Koko to finish in 'h' hours.
 *
 * Time Complexity:
 * - O(n * log m), where n is the number of piles and m is the maximum pile size.
 * - For each binary search iteration (log m), we scan all piles (O(n)) to check validity.
 */
class KokoEatingBananas {

    public int minEatingSpeed(int[] piles, int h) {
        // h hours; max she can eat per hour is max(piles[])
        // min she has to eat per hour is 1
        int high = Arrays.stream(piles).max().getAsInt();
        int low = 1;
        // the search space is monotonic
        int answer = Integer.MAX_VALUE;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (isValid(piles, mid, h)) {
                answer = Math.min(answer, mid);
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return answer;
    }

    public boolean isValid(int[] piles, int k, int h) {
        long hoursNeeded = 0; // Use long to avoid overflow
        for (int pile : piles) {
            hoursNeeded += (pile + k - 1) / k;
        }
        return hoursNeeded <= h;
    }
}
