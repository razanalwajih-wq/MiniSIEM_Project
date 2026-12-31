package model;

public class SecurityEvent {
    public int id;
    public String source;    // SSH, Firewall, DNS, DB
    public String ip;
    public String user;
    public String host;
    public String action;    // LOGIN_FAIL, PORT_SCAN, SQL_INJECTION, ACCESS_GRANTED
    public int riskScore;
    public String timestamp;

    public SecurityEvent(int id, String source, String ip, String user, String host, String action, int riskScore, String timestamp) {
        this.id = id;
        this.source = source;
        this.ip = ip;
        this.user = user;
        this.host = host;
        this.action = action;
        this.riskScore = riskScore;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("[#%d | %s | %s] IP:%s -> User:%s -> Host:%s | Action:%s (Risk:%d)",
                id, timestamp, source, ip, user, host, action, riskScore);
    }
}