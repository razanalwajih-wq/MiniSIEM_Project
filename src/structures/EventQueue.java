package structures;

import model.SecurityEvent;

public class EventQueue {
    private static class Node {
        SecurityEvent data;
        Node next;
        Node(SecurityEvent data) { this.data = data; }
    }

    private Node front, rear;
    private int size = 0;

    // Add (Enqueue)
    public void enqueue(SecurityEvent event) {
        Node newNode = new Node(event);
        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    // Delete (Dequeue)
    public SecurityEvent dequeue() {
        if (front == null) return null;
        SecurityEvent data = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return data;
    }

    // Display
    public void display() {
        System.out.println("--- [Queue] Pending Stream Buffer (" + size + ") ---");
        Node curr = front;
        while (curr != null) {
            System.out.println("  " + curr.data);
            curr = curr.next;
        }
    }

    // Search
    public SecurityEvent searchByIp(String ip) {
        Node curr = front;
        while (curr != null) {
            if (curr.data.ip.equals(ip)) return curr.data;
            curr = curr.next;
        }
        return null;
    }

    public boolean isEmpty() { return front == null; }
}