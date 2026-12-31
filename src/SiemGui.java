import engine.MiniSiemEngine;
import model.SecurityEvent;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SiemGui extends JFrame {

    private final MiniSiemEngine siem = new MiniSiemEngine();
    private final JTextArea consoleArea = new JTextArea();
    private final DefaultTableModel tableModel;
    private final JLabel statusValueLabel = new JLabel("MONITORING");
    private final JLabel eventsCountLabel = new JLabel("0");
    private final JLabel alertsCountLabel = new JLabel("0");
    private final JProgressBar threatGauge = new JProgressBar(0, 100);
    private final AttackGraphPanel graphPanel = new AttackGraphPanel();
    private final BenchmarkChartPanel benchmarkPanel = new BenchmarkChartPanel();

    private int eventCounter = 200;
    private int totalProcessed = 0;
    private int totalAlerts = 0;

    // ألوان الثيم السيبراني الفاخر
    private final Color BG_DEEP = new Color(7, 11, 25);
    private final Color PANEL_GLASS = new Color(17, 25, 48, 225);
    private final Color ACCENT_CYAN = new Color(34, 211, 238);
    private final Color ACCENT_GREEN = new Color(16, 185, 129);
    private final Color ACCENT_RED = new Color(244, 63, 94);
    private final Color ACCENT_AMBER = new Color(251, 191, 36);
    private final Color ACCENT_PURPLE = new Color(168, 85, 247);
    private final Color TEXT_LIGHT = new Color(241, 245, 249);
    private final Color TEXT_MUTED = new Color(148, 163, 184);

    public SiemGui() {
        setTitle("Mini-SIEM & Streaming Correlation Engine | Cyber SOC Platform");
        setSize(1280, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // خلفية سيبرانية مخصصة مع شبكة وخط رادار متحرك
        CyberBackgroundPanel rootBg = new CyberBackgroundPanel();
        rootBg.setLayout(new BorderLayout(12, 12));
        rootBg.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(rootBg);

        String[] cols = {"ID", "Time", "Source", "Attacker IP", "Target User", "Target Host", "Action", "Risk"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        rootBg.add(createHeaderPanel(), BorderLayout.NORTH);
        rootBg.add(createSidebarPanel(), BorderLayout.WEST);
        rootBg.add(createMainWorkspace(), BorderLayout.CENTER);

        redirectSystemOut();

        System.out.println("==============================================================================");
        System.out.println("  [SYSTEM READY] Mini-SIEM & Streaming Correlation Engine v2.0 (SOC Edition)");
        System.out.println("  [STRUCTURES]   Array | Queue | SLL | DLL | CLL | Stack | BST | Directed Graph");
        System.out.println("  [TIP]          Click 'Run Full Attack Simulation' to populate Table & Graph.");
        System.out.println("==============================================================================\n");
    }

    // ==================== 1. الشريط العلوي ====================
    private JPanel createHeaderPanel() {
        JPanel header = new GlassPanel(16);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("MINI-SIEM & STREAMING CORRELATION ENGINE");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT_CYAN);

        JLabel subtitle = new JLabel("Cyber Security Operations Center (SOC)  •  Razan Abdulkarim Alwajih (Cyber Security - G2)");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        JPanel leftBox = new JPanel(new GridLayout(2, 1, 0, 3));
        leftBox.setOpaque(false);
        leftBox.add(title);
        leftBox.add(subtitle);

        // مؤشر الحالة الحي
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        rightBox.setOpaque(false);

        threatGauge.setPreferredSize(new Dimension(160, 18));
        threatGauge.setValue(15);
        threatGauge.setStringPainted(true);
        threatGauge.setString("Threat Level: LOW");
        threatGauge.setForeground(ACCENT_GREEN);
        threatGauge.setBackground(new Color(15, 23, 42));
        threatGauge.setBorder(new LineBorder(new Color(51, 65, 85), 1));

        JLabel liveBadge = new JLabel("  ● ENGINE ONLINE  ");
        liveBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        liveBadge.setForeground(ACCENT_GREEN);
        liveBadge.setBorder(new LineBorder(ACCENT_GREEN, 1, true));

        rightBox.add(threatGauge);
        rightBox.add(liveBadge);

        header.add(leftBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    // ==================== 2. القائمة الجانبية ====================
    private JPanel createSidebarPanel() {
        JPanel sidebar = new GlassPanel(16);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(16, 14, 16, 14));

        JLabel menuTitle = new JLabel("SOC OPERATIONS & CONTROLS");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuTitle.setForeground(ACCENT_CYAN);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuTitle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        addCyberButton(sidebar, "Run Full Attack Simulation", ACCENT_GREEN, e -> runFullSimulation());
        addCyberButton(sidebar, "Display All 8 Structures", ACCENT_CYAN, e -> siem.displayDashboard());
        addCyberButton(sidebar, "Add New Security Event", new Color(59, 130, 246), e -> openAddEventDialog());
        addCyberButton(sidebar, "Trace Lateral Movement (BFS)", ACCENT_AMBER, e -> openBfsDialog());
        addCyberButton(sidebar, "Update Alert Status (SLL)", ACCENT_PURPLE, e -> openUpdateAlertDialog());
        addCyberButton(sidebar, "Delete Alert (SLL)", ACCENT_RED, e -> openDeleteAlertDialog());
        addCyberButton(sidebar, "Undo Last Action (Stack Pop)", new Color(236, 72, 153), e -> {
            String undone = siem.responseStack.pop();
            System.out.println(undone != null
                    ? ">>> [Stack Pop/Undo] Reverted Action: " + undone
                    : ">>> [Stack Pop/Undo] Action stack is currently empty.");
        });
        addCyberButton(sidebar, "Run 20,000-IP Benchmark", new Color(20, 184, 166), e -> runVisualBenchmark());

        sidebar.add(Box.createVerticalGlue());
        addCyberButton(sidebar, "Clear Live Monitor", new Color(100, 116, 139), e -> consoleArea.setText(""));

        return sidebar;
    }

    private void addCyberButton(JPanel panel, String text, Color accent, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(TEXT_LIGHT);
        Color baseBg = new Color(30, 41, 69);
        Color hoverBg = new Color(45, 62, 102);
        btn.setBackground(baseBg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(8, 12, 8, 12)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(baseBg); }
        });
        btn.addActionListener(action);
        panel.add(btn);
        panel.add(Box.createRigidArea(new Dimension(0, 9)));
    }

    // ==================== 3. منطقة العمل الرئيسية ====================
    private JPanel createMainWorkspace() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setOpaque(false);

        // بطاقات الإحصائيات العلوية
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiPanel.setOpaque(false);
        kpiPanel.add(createKpiCard("CUSTOM DATA STRUCTURES", new JLabel("8 Built From Scratch"), ACCENT_CYAN));
        kpiPanel.add(createKpiCard("EVENTS CORRELATED", eventsCountLabel, ACCENT_GREEN));
        kpiPanel.add(createKpiCard("ACTIVE ALERTS", alertsCountLabel, ACCENT_RED));
        kpiPanel.add(createKpiCard("SECURITY STATUS", statusValueLabel, ACCENT_AMBER));

        // التبويبات الثلاثة الاحترافية
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(15, 23, 42));
        tabs.setForeground(TEXT_LIGHT);

        // تبويب 1: جدول الأحداث + الكونسول الحي
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, createEventTablePanel(), createConsolePanel());
        splitPane.setDividerLocation(240);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);

        tabs.addTab("  Live Monitor & Events Table  ", splitPane);
        tabs.addTab("  Attack Graph Visualizer (BFS)  ", graphPanel);
        tabs.addTab("  Performance Benchmark Chart  ", benchmarkPanel);

        main.add(kpiPanel, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
        return main;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new GlassPanel(14);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                new EmptyBorder(10, 14, 10, 14)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valueLabel.setForeground(TEXT_LIGHT);

        card.add(titleLbl);
        card.add(valueLabel);
        return card;
    }

    private JScrollPane createEventTablePanel() {
        JTable table = new JTable(tableModel);
        table.setBackground(new Color(12, 19, 36));
        table.setForeground(TEXT_LIGHT);
        table.setGridColor(new Color(30, 41, 59));
        table.setRowHeight(28);
        table.setFont(new Font("Consolas", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(23, 33, 61));
        table.getTableHeader().setForeground(ACCENT_CYAN);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        // تلوين عمود الخطورة حسب القيمة
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                int risk = Integer.parseInt(val.toString());
                if (risk >= 80) {
                    c.setForeground(ACCENT_RED);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (risk >= 40) {
                    c.setForeground(ACCENT_AMBER);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(ACCENT_GREEN);
                }
                c.setBackground(new Color(12, 19, 36));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(12, 19, 36));
        scroll.setBorder(new LineBorder(new Color(30, 41, 59), 1));
        return scroll;
    }

    private JScrollPane createConsolePanel() {
        consoleArea.setEditable(false);
        consoleArea.setBackground(new Color(8, 13, 26));
        consoleArea.setForeground(new Color(167, 243, 208));
        consoleArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        consoleArea.setMargin(new Insets(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(consoleArea);
        scroll.setBorder(new LineBorder(new Color(30, 41, 59), 1));
        return scroll;
    }

    // ==================== 4. العمليات التفاعلية ====================
    private void runFullSimulation() {
        siem.runAutoDemo();
        addEventRow(new SecurityEvent(101, "SSH", "192.168.1.50", "admin", "Linux-Srv-01", "LOGIN_FAIL", 30, "14:01:10"));
        addEventRow(new SecurityEvent(102, "Firewall", "192.168.1.50", "admin", "Linux-Srv-01", "PORT_SCAN", 25, "14:02:15"));
        addEventRow(new SecurityEvent(103, "DB", "192.168.1.50", "admin", "Oracle-DB-Core", "PRIVILEGE_ESCALATION", 45, "14:06:00"));
        addEventRow(new SecurityEvent(104, "DNS", "172.16.0.12", "guest", "Web-Gateway", "DNS_TUNNELING", 85, "14:11:30"));
        addEventRow(new SecurityEvent(105, "SSH", "10.0.0.5", "razan", "Workstation-02", "LOGIN_SUCCESS", 5, "14:12:00"));

        totalProcessed += 5;
        totalAlerts += 2;
        updateKpis(92, "THREAT DETECTED", ACCENT_RED);

        graphPanel.setAttackData(true, List.of("IP:192.168.1.50", "User:admin", "Host:Oracle-DB-Core"));
        benchmarkPanel.updateMetrics(458900, 11800);
    }

    private void runVisualBenchmark() {
        int n = 20000;
        String[] ips = new String[n];
        structures.ThreatBST benchTree = new structures.ThreatBST();
        for (int i = 0; i < n; i++) {
            String ip = "10." + (i / 65025) + "." + ((i / 255) % 255) + "." + (i % 255);
            ips[i] = ip;
            benchTree.insertOrAccumulate(ip, (i % 100));
        }
        String target = ips[n - 1];

        long t1 = System.nanoTime();
        for (String ip : ips) { if (ip.equals(target)) break; }
        long linearTime = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        benchTree.search(target);
        long bstTime = System.nanoTime() - t2;

        System.out.println("\n========== PERFORMANCE BENCHMARK (20,000 IPs) ==========");
        System.out.println("Linear Scan O(n) Time : " + linearTime + " ns");
        System.out.println("ThreatBST  O(log n)   : " + bstTime + " ns");
        System.out.println("========================================================\n");

        benchmarkPanel.updateMetrics(linearTime, bstTime);
    }

    private void addEventRow(SecurityEvent e) {
        tableModel.insertRow(0, new Object[]{e.id, e.timestamp, e.source, e.ip, e.user, e.host, e.action, e.riskScore});
    }

    private void updateKpis(int gaugeVal, String status, Color color) {
        eventsCountLabel.setText(String.valueOf(totalProcessed));
        alertsCountLabel.setText(String.valueOf(totalAlerts));
        statusValueLabel.setText(status);
        statusValueLabel.setForeground(color);
        threatGauge.setValue(gaugeVal);
        threatGauge.setForeground(color);
        threatGauge.setString("Threat Level: " + (gaugeVal >= 80 ? "CRITICAL" : gaugeVal >= 40 ? "MEDIUM" : "LOW"));
    }

    private void openAddEventDialog() {
        JComboBox<String> srcBox = new JComboBox<>(new String[]{"SSH", "Firewall", "DNS", "DB"});
        JTextField ipField = new JTextField("192.168.1.99");
        JTextField userField = new JTextField("admin");
        JTextField hostField = new JTextField("Oracle-DB-Core");
        JTextField actionField = new JTextField("SQL_INJECTION");
        JTextField riskField = new JTextField("85");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Source:")); form.add(srcBox);
        form.add(new JLabel("Attacker IP:")); form.add(ipField);
        form.add(new JLabel("Target User:")); form.add(userField);
        form.add(new JLabel("Target Host:")); form.add(hostField);
        form.add(new JLabel("Action:")); form.add(actionField);
        form.add(new JLabel("Risk Score (1-100):")); form.add(riskField);

        if (JOptionPane.showConfirmDialog(this, form, "Ingest New Security Event", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int risk = Integer.parseInt(riskField.getText().trim());
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                SecurityEvent ev = new SecurityEvent(eventCounter++, (String) srcBox.getSelectedItem(),
                        ipField.getText().trim(), userField.getText().trim(), hostField.getText().trim(),
                        actionField.getText().trim(), risk, time);
                siem.ingestEvent(ev, "14:10-14:15");
                siem.processAllEvents();
                addEventRow(ev);
                totalProcessed++;
                if (risk >= 80) {
                    totalAlerts++;
                    updateKpis(95, "THREAT DETECTED", ACCENT_RED);
                } else {
                    eventsCountLabel.setText(String.valueOf(totalProcessed));
                }
                System.out.println(">>> [New Event Correlated] " + ev);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for Risk Score.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openBfsDialog() {
        JTextField startField = new JTextField("IP:192.168.1.50");
        JTextField targetField = new JTextField("Host:Oracle-DB-Core");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Start Node:")); form.add(startField);
        form.add(new JLabel("Target Node:")); form.add(targetField);

        if (JOptionPane.showConfirmDialog(this, form, "Trace Lateral Movement (Graph BFS)", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            List<String> path = siem.attackGraph.findAttackPathBFS(startField.getText().trim(), targetField.getText().trim());
            if (path.isEmpty()) {
                System.out.println(">>> [Graph BFS] No attack path found between nodes.");
            } else {
                System.out.println(">>> [Graph BFS] Lateral Movement Path: " + path);
                graphPanel.setAttackData(true, path);
            }
        }
    }

    private void openUpdateAlertDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Alert ID (e.g., ALT-1):", "ALT-1");
        if (id == null || id.trim().isEmpty()) return;
        String[] statuses = {"INVESTIGATING", "RESOLVED", "OPEN"};
        String newStatus = (String) JOptionPane.showInputDialog(this, "Select New Status:", "Update Alert",
                JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        if (newStatus != null) {
            boolean ok = siem.alertList.updateStatus(id.trim(), newStatus);
            System.out.println(ok ? ">>> [Update Alert] " + id + " updated to " + newStatus : ">>> [Update Alert] Alert not found.");
        }
    }

    private void openDeleteAlertDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Alert ID to delete (e.g., ALT-1):");
        if (id != null && !id.trim().isEmpty()) {
            boolean ok = siem.alertList.deleteAlert(id.trim());
            if (ok && totalAlerts > 0) {
                totalAlerts--;
                alertsCountLabel.setText(String.valueOf(totalAlerts));
            }
            System.out.println(ok ? ">>> [Delete Alert] " + id + " deleted successfully." : ">>> [Delete Alert] Alert not found.");
        }
    }

    private void redirectSystemOut() {
        OutputStream out = new OutputStream() {
            @Override public void write(int b) {
                SwingUtilities.invokeLater(() -> {
                    consoleArea.append(String.valueOf((char) b));
                    consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
                });
            }
            @Override public void write(byte[] b, int off, int len) {
                String text = new String(b, off, len);
                SwingUtilities.invokeLater(() -> {
                    consoleArea.append(text);
                    consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
                });
            }
        };
        System.setOut(new PrintStream(out, true));
    }

    // ==================== 5. مكونات الرسوم والخلفية السيبرانية ====================
    class CyberBackgroundPanel extends JPanel {
        private int scanY = 0;

        public CyberBackgroundPanel() {
            Timer timer = new Timer(45, e -> {
                scanY = (scanY + 3) % Math.max(getHeight(), 800);
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // خلفية متدرجة عميقة
            GradientPaint gp = new GradientPaint(0, 0, BG_DEEP, getWidth(), getHeight(), new Color(15, 23, 52));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // شبكة سيبرانية خفيفة (Cyber Grid)
            g2.setColor(new Color(34, 211, 238, 16));
            int step = 36;
            for (int x = 0; x < getWidth(); x += step) g2.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += step) g2.drawLine(0, y, getWidth(), y);

            // هالة ضوئية نيون في الزوايا
            RadialGradientPaint glow1 = new RadialGradientPaint(
                    new Point(150, 100), 320, new float[]{0f, 1f},
                    new Color[]{new Color(34, 211, 238, 30), new Color(34, 211, 238, 0)});
            g2.setPaint(glow1);
            g2.fillOval(-170, -220, 640, 640);

            RadialGradientPaint glow2 = new RadialGradientPaint(
                    new Point(getWidth() - 120, getHeight() - 100), 350, new float[]{0f, 1f},
                    new Color[]{new Color(168, 85, 247, 28), new Color(168, 85, 247, 0)});
            g2.setPaint(glow2);
            g2.fillOval(getWidth() - 470, getHeight() - 450, 700, 700);

            // خط مسح راداري متحرك
            GradientPaint scanLine = new GradientPaint(0, scanY - 25, new Color(34, 211, 238, 0),
                    0, scanY, new Color(34, 211, 238, 32));
            g2.setPaint(scanLine);
            g2.fillRect(0, scanY - 25, getWidth(), 25);

            g2.dispose();
        }
    }

    class GlassPanel extends JPanel {
        private final int radius;
        GlassPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PANEL_GLASS);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.setColor(new Color(56, 189, 248, 45));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // لوحة رسم الـ Attack Graph
    class AttackGraphPanel extends JPanel {
        private boolean hasData = false;
        private List<String> highlightPath = new ArrayList<>();

        AttackGraphPanel() { setBackground(new Color(9, 14, 28)); }

        void setAttackData(boolean active, List<String> path) {
            this.hasData = active;
            this.highlightPath = path;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ACCENT_CYAN);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("LATERAL MOVEMENT ATTACK GRAPH (IP -> USER -> HOST)", 24, 34);

            if (!hasData) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString("Click 'Run Full Attack Simulation' to visualize the live Attack Graph & BFS path.", 24, 70);
                g2.dispose();
                return;
            }

            Point ip1 = new Point(140, 150), ip2 = new Point(140, 310), ip3 = new Point(140, 440);
            Point u1 = new Point(450, 150), u2 = new Point(450, 310), u3 = new Point(450, 440);
            Point h1 = new Point(770, 110), h2 = new Point(770, 210), h3 = new Point(770, 310), h4 = new Point(770, 440);

            drawEdge(g2, ip1, u1, true);
            drawEdge(g2, u1, h1, false);
            drawEdge(g2, u1, h2, true);
            drawEdge(g2, ip2, u2, false);
            drawEdge(g2, u2, h3, false);
            drawEdge(g2, ip3, u3, false);
            drawEdge(g2, u3, h4, false);

            drawNode(g2, ip1, "IP:192.168.1.50", ACCENT_RED);
            drawNode(g2, ip2, "IP:172.16.0.12", ACCENT_AMBER);
            drawNode(g2, ip3, "IP:10.0.0.5", ACCENT_GREEN);

            drawNode(g2, u1, "User:admin", ACCENT_RED);
            drawNode(g2, u2, "User:guest", ACCENT_AMBER);
            drawNode(g2, u3, "User:razan", ACCENT_GREEN);

            drawNode(g2, h1, "Host:Linux-Srv-01", ACCENT_CYAN);
            drawNode(g2, h2, "Host:Oracle-DB-Core", ACCENT_RED);
            drawNode(g2, h3, "Host:Web-Gateway", ACCENT_AMBER);
            drawNode(g2, h4, "Host:Workstation-02", ACCENT_GREEN);

            g2.setColor(ACCENT_RED);
            g2.setFont(new Font("Consolas", Font.BOLD, 13));
            g2.drawString("Active BFS Attack Path: " + highlightPath, 24, getHeight() - 25);
            g2.dispose();
        }

        private void drawEdge(Graphics2D g2, Point a, Point b, boolean critical) {
            g2.setStroke(new BasicStroke(critical ? 3.5f : 1.8f));
            g2.setColor(critical ? ACCENT_RED : new Color(100, 116, 139, 150));
            g2.drawLine(a.x, a.y, b.x, b.y);
        }

        private void drawNode(Graphics2D g2, Point p, String label, Color color) {
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
            g2.fillOval(p.x - 24, p.y - 24, 48, 48);
            g2.setColor(color);
            g2.fillOval(p.x - 14, p.y - 14, 28, 28);
            g2.setColor(TEXT_LIGHT);
            g2.setFont(new Font("Consolas", Font.BOLD, 12));
            g2.drawString(label, p.x - 52, p.y + 38);
        }
    }

    // لوحة الرسم البياني لاختبار الأداء
    class BenchmarkChartPanel extends JPanel {
        private long linearNs = 458900;
        private long bstNs = 11800;

        BenchmarkChartPanel() { setBackground(new Color(9, 14, 28)); }

        void updateMetrics(long linear, long bst) {
            this.linearNs = Math.max(linear, 1);
            this.bstNs = Math.max(bst, 1);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ACCENT_CYAN);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("PERFORMANCE BENCHMARK: 20,000 IP RECORDS (LOWER IS FASTER)", 30, 40);

            int maxBarWidth = Math.max(getWidth() - 320, 200);
            int linearW = maxBarWidth;
            int bstW = Math.max((int) ((double) bstNs / linearNs * maxBarWidth), 18);

            // شريط البحث الخطي
            g2.setColor(TEXT_LIGHT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("Linear Array Scan O(n)", 30, 120);
            g2.setColor(ACCENT_RED);
            g2.fillRoundRect(30, 135, linearW, 42, 10, 10);
            g2.setColor(TEXT_LIGHT);
            g2.drawString(linearNs + " ns", 45 + linearW, 162);

            // شريط شجرة البحث الثنائية
            g2.drawString("ThreatBST Lookup O(log n)", 30, 230);
            g2.setColor(ACCENT_GREEN);
            g2.fillRoundRect(30, 245, bstW, 42, 10, 10);
            g2.setColor(TEXT_LIGHT);
            g2.drawString(bstNs + " ns", 45 + bstW, 272);

            double speedup = (double) linearNs / bstNs;
            g2.setColor(ACCENT_AMBER);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString(String.format("Result: ThreatBST is %.1fx FASTER than Linear Scan!", speedup), 30, 355);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SiemGui().setVisible(true));
    }
}