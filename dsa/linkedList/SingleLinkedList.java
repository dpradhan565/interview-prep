
public class SingleLinkedList {

    public static void main(String[] args) {
        LinkedList list = new LinkedList();
        list.insertAtStart(4);
        list.insertAtStart(8);
        list.traverse();
    }
}

class LinkedList {

    Node head;
    Node tail;
    int size;

    public LinkedList() {
        size = 0;
    }

    public void insertAtStart(int value) {
        Node node = new Node(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size = size + 1;
    }

    public void traverse() {
        Node temp = head;
        while (temp != null) {
            System.out.println(temp.value);
            temp = temp.next;
        }
    }

    public void insertAtEnd(int value) {
        if (tail == null) {
            insertAtStart(value);
        }
        Node node = new Node(value);
        tail.next = node;
        tail = node;
        size = size + 1;
    }

    public void insertAtPosition(int value, int pos) {
        if (pos < 0 || pos > size) {
            throw new IllegalArgumentException("Invalid Position");
        }
        if (pos == 0) {
            insertAtStart(value);
            return;
        }
        if (pos == size) {
            insertAtEnd(value);
            return;
        }
        Node temp = head;
        for (int i = 1; i < pos; i++) { // stop at pos-1,start from 1 as we are already at head
            temp = temp.next;
        }
        Node node = new Node(value);
        node.next = temp.next;
        temp.next = node;
        size++;

    }

    public void deleteStart() {
        if (head == null) {
            return;
        }
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            head = head.next;
        }
        size--;
    }

    public void deleteLast() {
        if (head == null) {
            return;
        }
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            Node temp = head;
            for (int i = 1; i < size - 1; i++) {
                temp = temp.next;
            }
            temp.next = null;
            tail = temp;
        }
        size--;
    }

    public void deleteAtPosition(int pos) {
        if (pos < 0 || pos >= size) {
            throw new IllegalArgumentException("Invalid Position");
        }
        if (pos == 0) {
            deleteStart();
            return;
        }
        if (pos == size - 1) {
            deleteLast();
            return;
        }

        Node temp = head;
        for (int i = 1; i < pos; i++) {
            temp = temp.next;
        }
        temp.next = temp.next.next;
    }
}

 class Node {

    int value;
    Node next;

    Node(int value) {
        this.value = value;
        this.next=null;
    }

}
