package structures;

public class WindowCircularList {
    private static class Node {
        String timeSlot;
        int eventCount;
        Node next;
        Node(String timeSlot, int eventCount) {
            this.timeSlot = timeSlot;
            this.eventCount = eventCount;
        }
    }

    private Node head = null, tail = null;

    // Add
    public void addSlot(String timeSlot, int count) {
        Node newNode = new Node(timeSlot, count);
        if (head == null) {
            head = tail = newNode;
            newNode.next = head;
        } else {
            tail.next = newNode;
            tail = newNode;
            tail.next = head;
        }
    }

    // Display
    public void displayWindow() {
        System.out.println("--- [Circular Linked List] Sliding Time-Wheel Slots ---");
        if (head == null) { System.out.println("  (Empty)"); return; }
        Node curr = head;
        do {
            System.out.print("  [" + curr.timeSlot + ": " + curr.eventCount + " events] -> ");
            curr = curr.next;
        } while (curr != head);
        System.out.println("(loops back to " + head.timeSlot + ")");
    }

    // Search & Update
    public boolean incrementSlot(String timeSlot) {
        if (head == null) return false;
        Node curr = head;
        do {
            if (curr.timeSlot.equals(timeSlot)) {
                curr.eventCount++;
                return true;
            }
            curr = curr.next;
        } while (curr != head);
        return false;
    }

    // Delete
    public boolean deleteSlot(String timeSlot) {
        if (head == null) return false;
        if (head == tail && head.timeSlot.equals(timeSlot)) {
            head = tail = null;
            return true;
        }
        Node curr = head, prev = tail;
        do {
            if (curr.timeSlot.equals(timeSlot)) {
                prev.next = curr.next;
                if (curr == head) head = curr.next;
                if (curr == tail) tail = prev;
                return true;
            }
            prev = curr;
            curr = curr.next;
        } while (curr != head);
        return false;
    }
}