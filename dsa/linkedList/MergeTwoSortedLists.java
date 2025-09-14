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
}

class MergeTwoSortedLists {
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        // Create a dummy node to simplify edge cases
        ListNode dummy = new ListNode();
        ListNode head = dummy; // Pointer to build the merged list

        // Traverse both lists while neither is empty
        while (list1 != null && list2 != null) {
            // Compare values of current nodes in both lists
            if (list1.val < list2.val) {
                head.next = list1;      // Append list1 node to merged list
                list1 = list1.next;     // Move to next node in list1
            } else {
                head.next = list2;      // Append list2 node to merged list
                list2 = list2.next;     // Move to next node in list2
            }
            head = head.next;           // Move the head pointer forward
        }

        // If any nodes are left in list1, append them
        while (list1 != null) {
            head.next = list1;
            list1 = list1.next;
            head = head.next;
        }

        // If any nodes are left in list2, append them
        while (list2 != null) {
            head.next = list2;
            list2 = list2.next;
            head = head.next;
        }

        // Return the merged list, skipping the dummy node
        return dummy.next;
    }
}
