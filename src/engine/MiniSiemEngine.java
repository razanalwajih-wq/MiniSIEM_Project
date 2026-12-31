package engine;

import model.SecurityEvent;
import structures.*;

import java.util.List;

public class MiniSiemEngine {
    public RuleArray ruleArray = new RuleArray(20);
    public EventQueue eventQueue = new EventQueue();
    public AlertSinglyList alertList = new AlertSinglyList();
    public SessionDoublyList timelineList = new SessionDoublyList();
    public WindowCircularList timeWindow = new WindowCircularList();
    public ActionStack responseStack = new ActionStack();
    public ThreatBST threatBST = new ThreatBST();
    public AttackGraph attackGraph = new AttackGraph();

    private int alertCounter = 1;

    public MiniSiemEngine() {
        // Default Detection Rules
        ruleArray.addRule("RULE-01: Cumulative IP Risk >= 80 triggers CRITICAL Alert");
        ruleArray.addRule("RULE-02: Multi-source activity (SSH + DB) flags Lateral Movement");
        ruleArray.addRule("RULE-03: DNS Tunneling anomaly detection enabled");

        // Sliding Time-Wheel Slots
        timeWindow.addSlot("14:00-14:05", 0);
        timeWindow.addSlot("14:05-14:10", 0);
        timeWindow.addSlot("14:10-14:15", 0);
    }

    public void ingestEvent(SecurityEvent event, String windowSlot) {
        eventQueue.enqueue(event);
        timeWindow.incrementSlot(windowSlot);
    }

    public void processAllEvents() {
        while (!eventQueue.isEmpty()) {
            SecurityEvent e = eventQueue.dequeue();
            timelineList.addEvent(e);
            threatBST.insertOrAccumulate(e.ip, e.riskScore);
            attackGraph.addEdge("IP:" + e.ip, "User:" + e.user);
            attackGraph.addEdge("User:" + e.user, "Host:" + e.host);

            ThreatBST.Node threatNode = threatBST.search(e.ip);
            if (threatNode != null && threatNode.totalRisk >= 80) {
                String alertId = "ALT-" + (alertCounter++);
                alertList.addAlert(alertId, "Coordinated Attack detected from " + e.ip + " on " + e.host + " (Risk=" + threatNode.totalRisk + ")");
                responseStack.push("BLOCK_IP " + e.ip + " [Triggered by " + alertId + "]");
            }
        }
    }

    public void displayDashboard() {
        System.out.println("\n================ MINI-SIEM FULL DASHBOARD ================");
        ruleArray.displayRules();
        timeWindow.displayWindow();
        threatBST.displayInOrder();
        attackGraph.displayGraph();
        alertList.displayAlerts();
        responseStack.display();
        timelineList.displayBackward();
        System.out.println("==========================================================\n");
    }

    // Benchmark: Linear Array Scan vs BST Lookup on 20,000 IPs
    public void runPerformanceBenchmark() {
        System.out.println("\n========== PERFORMANCE BENCHMARK (20,000 IPs) ==========");
        int n = 20000;
        String[] ips = new String[n];
        ThreatBST benchTree = new ThreatBST();
        for (int i = 0; i < n; i++) {
            String ip = "10." + (i / 65025) + "." + ((i / 255) % 255) + "." + (i % 255);
            ips[i] = ip;
            benchTree.insertOrAccumulate(ip, (i % 100));
        }
        String target = ips[n - 1];

        long t1 = System.nanoTime();
        for (String ip : ips) {
            if (ip.equals(target)) break;
        }
        long linearTime = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        benchTree.search(target);
        long bstTime = System.nanoTime() - t2;

        System.out.println("Target IP: " + target);
        System.out.println("Linear Scan O(n) Time : " + linearTime + " ns");
        System.out.println("ThreatBST  O(log n)   : " + bstTime + " ns");
        System.out.println("========================================================\n");
    }

    public void runAutoDemo() {
        System.out.println(">>> Ingesting Multi-Source Security Stream (SSH, Firewall, DNS, DB)...");
        ingestEvent(new SecurityEvent(101, "SSH", "192.168.1.50", "admin", "Linux-Srv-01", "LOGIN_FAIL", 30, "14:01:10"), "14:00-14:05");
        ingestEvent(new SecurityEvent(102, "Firewall", "192.168.1.50", "admin", "Linux-Srv-01", "PORT_SCAN", 25, "14:02:15"), "14:00-14:05");
        ingestEvent(new SecurityEvent(103, "DB", "192.168.1.50", "admin", "Oracle-DB-Core", "PRIVILEGE_ESCALATION", 45, "14:06:00"), "14:05-14:10");
        ingestEvent(new SecurityEvent(104, "DNS", "172.16.0.12", "guest", "Web-Gateway", "DNS_TUNNELING", 85, "14:11:30"), "14:10-14:15");
        ingestEvent(new SecurityEvent(105, "SSH", "10.0.0.5", "razan", "Workstation-02", "LOGIN_SUCCESS", 5, "14:12:00"), "14:10-14:15");

        eventQueue.display();
        processAllEvents();
        displayDashboard();

        // Lateral Movement Path Search (Graph BFS)
        List<String> path = attackGraph.findAttackPathBFS("IP:192.168.1.50", "Host:Oracle-DB-Core");
        System.out.println(">>> [Graph BFS] Lateral Movement Path Detected: " + path);

        // Demonstrate Update & Delete operations across structures
        alertList.updateStatus("ALT-1", "INVESTIGATING");
        System.out.println(">>> [Update] ALT-1 status updated to INVESTIGATING.");
        String undone = responseStack.pop();
        System.out.println(">>> [Stack Pop/Undo] Reverted last action: " + undone);

        runPerformanceBenchmark();
    }
}