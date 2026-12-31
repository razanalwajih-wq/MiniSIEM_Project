package structures;

public class ThreatBST {
    public static class Node {
        public String ip;
        public int totalRisk;
        Node left, right;

        Node(String ip, int totalRisk) {
            this.ip = ip;
            this.totalRisk = totalRisk;
        }
    }

    private Node root;

    // Add / Update Risk
    public void insertOrAccumulate(String ip, int risk) {
        root = insertRec(root, ip, risk);
    }

    private Node insertRec(Node node, String ip, int risk) {
        if (node == null) return new Node(ip, risk);
        int cmp = ip.compareTo(node.ip);
        if (cmp < 0) node.left = insertRec(node.left, ip, risk);
        else if (cmp > 0) node.right = insertRec(node.right, ip, risk);
        else node.totalRisk += risk; // Update existing IP risk score
        return node;
    }

    // Search
    public Node search(String ip) {
        Node curr = root;
        while (curr != null) {
            int cmp = ip.compareTo(curr.ip);
            if (cmp == 0) return curr;
            curr = (cmp < 0) ? curr.left : curr.right;
        }
        return null;
    }

    // Delete
    public void delete(String ip) {
        root = deleteRec(root, ip);
    }

    private Node deleteRec(Node node, String ip) {
        if (node == null) return null;
        int cmp = ip.compareTo(node.ip);
        if (cmp < 0) node.left = deleteRec(node.left, ip);
        else if (cmp > 0) node.right = deleteRec(node.right, ip);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node min = findMin(node.right);
            node.ip = min.ip;
            node.totalRisk = min.totalRisk;
            node.right = deleteRec(node.right, min.ip);
        }
        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // Display (In-Order Traversal)
    public void displayInOrder() {
        System.out.println("--- [Binary Search Tree] IP Threat Intelligence Index ---");
        inOrderRec(root);
    }

    private void inOrderRec(Node node) {
        if (node == null) return;
        inOrderRec(node.left);
        String level = (node.totalRisk >= 80) ? "CRITICAL" : (node.totalRisk >= 40 ? "SUSPICIOUS" : "LOW");
        System.out.printf("  IP: %-15s | Cumulative Risk: %-4d | Level: %s%n", node.ip, node.totalRisk, level);
        inOrderRec(node.right);
    }
}