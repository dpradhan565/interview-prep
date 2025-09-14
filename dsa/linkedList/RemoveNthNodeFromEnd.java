/**
 * Definition for singly-linked list.
 * public class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode() {}
 *     ListNode(int val) { this.val = val; }
 *     ListNode(int val, ListNode next) { this.val = val; this.next = next; }
 * }
 */

class RemoveNthNodeFromEnd {
    public ListNode removeNthFromEnd(ListNode head, int n) {
        // Step 1: Move the 'fast' pointer n steps ahead
        ListNode fast = head;
        for (int i = 0; i < n; i++) {
            if (fast == null) return head; // If n is greater than the length of the list
            fast = fast.next;
        }

        // Step 2: If fast is null, it means we need to remove the head node
        if (fast == null) {
            return head.next;
        }

        // Step 3: Move both 'slow' and 'fast' pointers until fast reaches the end
        ListNode slow = head;
        while (fast.next != null) {
            slow = slow.next;
            fast = fast.next;
        }

        // Step 4: Skip the target node
        slow.next = slow.next.next;

        // Step 5: Return the head of the modified list
        return head;
    }
}
