public class DoubleLinkedListImpl {
    
}
class Node {
    int value;
    Node next;
    Node prev;
    Node() {}
    Node(int value) {
        this.value = value;
        this.next = null;
        this.prev = null;
    }
}