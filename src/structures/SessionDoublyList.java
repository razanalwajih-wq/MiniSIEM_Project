package structures;

import model.SecurityEvent;

public class SessionDoublyList {
    private static class Node {
        SecurityEvent event;
        Node prev, next;
        Node(SecurityEvent event) { this.event = event; }
    }

    private Node head, tail;

    // Add
    public void addEvent(SecurityEvent event) {
        Node newNode = new Node(event);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
    }

    // Display Forward
    public void displayForward() {
        System.out.println("--- [Doubly Linked List] Forensic Timeline (Oldest -> Newest) ---");
        Node curr = head;
        while (curr != null) {
            System.out.println("  " + curr.event);
            curr = curr.next;
        }
    }

    // Display Backward
    public void displayBackward() {
        System.out.println("--- [Doubly Linked List] Forensic Timeline (Newest -> Oldest) ---");
        Node curr = tail;
        while (curr != null) {
            System.out.println("  " + curr.event);
            curr = curr.prev;
        }
    }

    // Search & Update
    public boolean updateEventAction(int eventId, String newAction) {
        Node curr = head;
        while (curr != null) {
            if (curr.event.id == eventId) {
                curr.event.action = newAction;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    // Delete
    public boolean deleteById(int eventId) {
        Node curr = head;
        while (curr != null) {
            if (curr.event.id == eventId) {
                if (curr.prev != null) curr.prev.next = curr.next;
                else head = curr.next;
                if (curr.next != null) curr.next.prev = curr.prev;
                else tail = curr.prev;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }
}