import engine.MiniSiemEngine;
import model.SecurityEvent;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        MiniSiemEngine siem = new MiniSiemEngine();
        Scanner sc = new Scanner(System.in);
        int nextEventId = 200;

        while (true) {
            System.out.println("\n=== Mini-SIEM & Streaming Correlation Engine ===");
            System.out.println("1. Run Full Cyber-Attack Simulation & Benchmark (Auto-Demo)");
            System.out.println("2. Add & Process New Security Event");
            System.out.println("3. Display Full SIEM Dashboard (All 8 Data Structures)");
            System.out.println("4. Search Lateral Movement Path (Graph BFS)");
            System.out.println("5. Update Alert Status (Singly Linked List)");
            System.out.println("6. Delete Alert / Undo Last Response Action (Stack Pop)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> siem.runAutoDemo();
                case 2 -> {
                    System.out.print("Source (SSH/Firewall/DNS/DB): "); String src = sc.nextLine();
                    System.out.print("Attacker IP: "); String ip = sc.nextLine();
                    System.out.print("Target User: "); String user = sc.nextLine();
                    System.out.print("Target Host: "); String host = sc.nextLine();
                    System.out.print("Action: "); String act = sc.nextLine();
                    System.out.print("Risk Score (1-100): "); int risk = sc.nextInt(); sc.nextLine();
                    siem.ingestEvent(new SecurityEvent(nextEventId++, src, ip, user, host, act, risk, "14:14:00"), "14:10-14:15");
                    siem.processAllEvents();
                    System.out.println("Event ingested and correlated successfully.");
                }
                case 3 -> siem.displayDashboard();
                case 4 -> {
                    System.out.print("Start Node (e.g., IP:192.168.1.50): "); String start = sc.nextLine();
                    System.out.print("Target Node (e.g., Host:Oracle-DB-Core): "); String target = sc.nextLine();
                    List<String> path = siem.attackGraph.findAttackPathBFS(start, target);
                    System.out.println(path.isEmpty() ? "No attack path found." : "Attack Path: " + path);
                }
                case 5 -> {
                    System.out.print("Alert ID (e.g., ALT-1): "); String id = sc.nextLine();
                    System.out.print("New Status (INVESTIGATING/RESOLVED): "); String st = sc.nextLine();
                    System.out.println(siem.alertList.updateStatus(id, st) ? "Updated!" : "Alert not found.");
                }
                case 6 -> {
                    System.out.print("Alert ID to delete (or press Enter to skip): "); String id = sc.nextLine();
                    if (!id.isEmpty()) {
                        System.out.println(siem.alertList.deleteAlert(id) ? "Alert deleted." : "Alert not found.");
                    }
                    String undone = siem.responseStack.pop();
                    System.out.println(undone != null ? "Undone Action: " + undone : "Action stack is empty.");
                }
                case 0 -> {
                    System.out.println("Shutting down Mini-SIEM Engine...");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}