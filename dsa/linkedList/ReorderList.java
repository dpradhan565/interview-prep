/**
 * Definition for singly-linked list.
 */
class ListNode {
    int val;
    ListNode next;

    // Default constructor
    ListNode() {}

    // Constructor with value
    ListNode(int val) { 
        this.val = val; 
    }

    // Constructor with value and next node
    ListNode(int val, ListNode next) { 
        this.val = val; 
        this.next = next; 
    }

    ListNode(int i, Object object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ReorderList {
    public void reorderList(ListNode head) {
        // Step 1: Find the middle of the list
        ListNode mid = findMid(head);

        // Step 2: Reverse the second half of the list
        ListNode start = reverseList(mid);

        // Step 3: Merge the two halves alternately
        ListNode dummy = new ListNode(); // Temporary dummy node to build the result
        ListNode temp = dummy;

        // Merge nodes from first and second half alternately
        while (head != null && start != null) {
            temp.next = head;     // Add node from first half
            head = head.next;
            temp = temp.next;

            temp.next = start;    // Add node from second half
            start = start.next;
            temp = temp.next;
        }

        // If any nodes are left in the second half (only possible when list has odd length)
        if (start != null) {
            temp.next = start;
            temp.next.next = null; // Ensure the list ends properly
        }
    }

    // Helper method to find the middle of the list
    public ListNode findMid(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;

        // Move fast by 2 steps and slow by 1 step
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        return slow; // Slow will be at the middle
    }

    // Helper method to reverse a linked list
    public ListNode reverseList(ListNode start) {
        ListNode prev = null;
        ListNode current = start;

        // Standard iterative reversal
        while (current != null) {
            ListNode next = current.next; // Store next node
            current.next = prev;          // Reverse the link
            prev = current;               // Move prev forward
            current = next;               // Move current forward
        }

        return prev; // New head of the reversed list
    }
}
