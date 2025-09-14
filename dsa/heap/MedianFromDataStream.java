import java.util.PriorityQueue;

class MedianFromDataStream {

    // Max-heap to store the smaller half of the numbers
    PriorityQueue<Integer> maxHeap = new PriorityQueue<>((a, b) -> b - a);

    // Min-heap to store the larger half of the numbers
    PriorityQueue<Integer> minHeap = new PriorityQueue<>();

    // Adds a number into the data structure
    public void addNum(int num) {
        // Step 1: Add to maxHeap (lower half)
        maxHeap.add(num);

        // Step 2: Balance by moving the largest from maxHeap to minHeap
        minHeap.add(maxHeap.poll());

        // Step 3: Ensure maxHeap has equal or one more element than minHeap
        if (minHeap.size() > maxHeap.size()) {
            maxHeap.add(minHeap.poll());
        }
    }

    // Returns the median of all elements so far
    public double findMedian() {
        // If the total number of elements is odd, maxHeap has the extra element
        if (minHeap.size() != maxHeap.size()) {
            return maxHeap.peek(); // Median is the top of maxHeap
        } else {
            // If even, median is the average of the tops of both heaps
            return (maxHeap.peek() + minHeap.peek()) / 2.0;
        }
    }
}

/**
 * Example usage:
 * MedianFromDataStream obj = new MedianFromDataStream();
 * obj.addNum(num);
 * double param_2 = obj.findMedian();
 */
