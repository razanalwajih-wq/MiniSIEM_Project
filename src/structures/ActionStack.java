package structures;

public class ActionStack {
    private static class Node {
        String action;
        Node next;
        Node(String action) { this.action = action; }
    }

    private Node top;

    // Add (Push)
    public void push(String action) {
        Node newNode = new Node(action);
        newNode.next = top;
        top = newNode;
    }

    // Delete (Pop / Undo)
    public String pop() {
        if (top == null) return null;
        String action = top.action;
        top = top.next;
        return action;
    }

    // Search
    public boolean search(String keyword) {
        Node curr = top;
        while (curr != null) {
            if (curr.action.toLowerCase().contains(keyword.toLowerCase())) return true;
            curr = curr.next;
        }
        return false;
    }

    // Display
    public void display() {
        System.out.println("--- [Stack] Analyst Response & Undo History (LIFO) ---");
        Node curr = top;
        while (curr != null) {
            System.out.println("  -> " + curr.action);
            curr = curr.next;
        }
    }
}