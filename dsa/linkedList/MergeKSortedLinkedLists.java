
import java.util.PriorityQueue;

 class ListNode {
      int val;
      ListNode next;
      ListNode() {}
      ListNode(int val) { this.val = val; }
      ListNode(int val, ListNode next) { this.val = val; this.next = next; }
  }
 

class MergeKSortedLinkedLists {
    public ListNode mergeKLists(ListNode[] lists) {
        // Create a dummy node to simplify list construction
        ListNode dummy = new ListNode(0, null);
        ListNode temp = dummy; // Pointer to build the merged list

        // Min-heap (priority queue) to always get the node with the smallest value
        PriorityQueue<ListNode> queue = new PriorityQueue<>((a, b) -> a.val - b.val);

        // Add the head of each non-null list to the priority queue
        for (ListNode node : lists) {
            if (node != null) {
                queue.add(node);
            }
        }

        // While the queue is not empty, extract the smallest node and add it to the result
        while (!queue.isEmpty()) {
            ListNode node = queue.poll(); // Get the node with the smallest value
            temp.next = node;             // Append it to the merged list
            temp = temp.next;             // Move the pointer forward

            // If the extracted node has a next node, add it to the queue
            if (node.next != null) {
                queue.add(node.next);
            }
        }

        // Return the head of the merged list (skipping the dummy node)
        return dummy.next;
    }
}
