import java.util.HashMap;
import java.util.Map;

class Node {
    int val;
    Node next;
    Node random;

    public Node(int val) {
        this.val = val;
        this.next = null;
        this.random = null;
    }
}


class CopyListWithRandomPointer {
    public Node copyRandomList(Node head) {
        Node current = head;
        Map<Node,Node> map = new HashMap();
        while(current != null){
            map.put(current,new Node(current.val));
            current=current.next;
        }
        current = head;
        while(current != null){
            Node copyCode = map.get(current);
            copyCode.next = map.get(current.next);
            copyCode.random = map.get(current.random);
            current = current.next;
        }
        return map.get(head);
    }
}