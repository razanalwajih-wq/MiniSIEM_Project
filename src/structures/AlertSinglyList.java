package structures;

public class AlertSinglyList {
    public static class AlertNode {
        public String alertId;
        public String message;
        public String status; // OPEN, INVESTIGATING, RESOLVED
        public int integrityHash;
        public AlertNode next;

        AlertNode(String alertId, String message, int prevHash) {
            this.alertId = alertId;
            this.message = message;
            this.status = "OPEN";
            this.integrityHash = (alertId + message + prevHash).hashCode();
        }
    }

    private AlertNode head;

    // Add
    public void addAlert(String alertId, String message) {
        int prevHash = 0;
        if (head == null) {
            head = new AlertNode(alertId, message, prevHash);
            return;
        }
        AlertNode curr = head;
        while (curr.next != null) curr = curr.next;
        prevHash = curr.integrityHash;
        curr.next = new AlertNode(alertId, message, prevHash);
    }

    // Display
    public void displayAlerts() {
        System.out.println("--- [Singly Linked List] Confirmed Security Alerts (Hash-Chained) ---");
        AlertNode curr = head;
        while (curr != null) {
            System.out.printf("  [%s] %s | Status: %s | Hash: %x%n",
                    curr.alertId, curr.message, curr.status, curr.integrityHash);
            curr = curr.next;
        }
    }

    // Search
    public AlertNode searchAlert(String alertId) {
        AlertNode curr = head;
        while (curr != null) {
            if (curr.alertId.equalsIgnoreCase(alertId)) return curr;
            curr = curr.next;
        }
        return null;
    }

    // Update
    public boolean updateStatus(String alertId, String newStatus) {
        AlertNode found = searchAlert(alertId);
        if (found == null) return false;
        found.status = newStatus;
        return true;
    }

    // Delete
    public boolean deleteAlert(String alertId) {
        if (head == null) return false;
        if (head.alertId.equalsIgnoreCase(alertId)) {
            head = head.next;
            return true;
        }
        AlertNode curr = head;
        while (curr.next != null) {
            if (curr.next.alertId.equalsIgnoreCase(alertId)) {
                curr.next = curr.next.next;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }
}