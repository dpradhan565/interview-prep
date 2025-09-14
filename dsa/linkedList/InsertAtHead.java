class InsertAtHead {

    public ListNode insertAtHead(ListNode head, int X) {
        ListNode node = new ListNode(X);
        if (head == null) {
            head = node;
        } else {
            node.next = head;
            head = node;
        }
        return head;
    }
    public static void main(String[] args) {
        InsertAtHead insertAtHead = new InsertAtHead();
        ListNode head = null;
        head = insertAtHead.insertAtHead(head, 10);
        head = insertAtHead.insertAtHead(head, 20);
        head = insertAtHead.insertAtHead(head, 30);
        
        // Print the list
        ListNode current = head;
        while (current != null) {
            System.out.print(current.val + " ");
            current = current.next;
        }
    }
}
class ListNode {
    int val;
    ListNode next;

    ListNode(int x) {
        val = x;
        next = null;
    }
}