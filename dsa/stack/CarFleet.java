
/**
 * Problem Description:
 * Given a target position and arrays representing the positions and speeds of cars on a road,
 * determine how many car fleets will arrive at the target. A car fleet is a group of cars that 
 * travel together at the same speed because a faster car cannot pass a slower car ahead of it, 
 * but can catch up and join its fleet.
 *
 * Intuition:
 * - Pair each car's position with its speed.
 * - Sort the cars by their starting positions in descending order (from closest to farthest from the target).
 * - For each car, calculate the time it will take to reach the target.
 * - Use a stack to keep track of the time to reach the target for each fleet.
 *   - If a car catches up to the fleet ahead (i.e., its time is less than or equal to the fleet's time), 
 *     it joins that fleet.
 *   - Otherwise, it forms a new fleet.
 *
 * Code Explanation:
 * - Create a list of pairs (position, speed) for each car.
 * - Sort the list in descending order of position.
 * - For each car, compute the time to reach the target.
 * - Use a stack to maintain the times of the fleets.
 *   - If the current car's time is less than or equal to the time at the top of the stack, 
 *     pop the stack (merge into the fleet ahead).
 *   - Push the current car's time onto the stack (new fleet).
 * - The size of the stack at the end gives the number of fleets.
 *
 * Time Complexity:
 * - Sorting the cars: O(n log n), where n is the number of cars.
 * - Iterating through the cars: O(n).
 * - Overall time complexity: O(n log n).
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
class CarFleet {

    public int carFleet(int target, int[] position, int[] speed) {
		int n = position.length;
		Stack<Double> timeToTargetStack = new Stack();
        List<int[]> positionSpeedArray = new ArrayList();
		for(int i=0;i<n;i++){
			positionSpeedArray.add(new int[]{position[i],speed[i]});
		}
		positionSpeedArray.sort((a,b)->{
			return Integer.compare(b[0],a[0]);
		});
		for(int j=0;j<n;j++){
			double time = (target-positionSpeedArray.get(j)[0])/positionSpeedArray.get(j)[1];
			if(!timeToTargetStack.isEmpty() && time <= timeToTargetStack.peek()){
				timeToTargetStack.pop();
            }
			timeToTargetStack.push(time);
        }
		return timeToTargetStack.size();
		
    }
}