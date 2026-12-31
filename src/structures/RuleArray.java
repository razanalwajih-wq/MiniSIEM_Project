package structures;

public class RuleArray {
    private String[] rules;
    private int size;

    public RuleArray(int capacity) {
        rules = new String[capacity];
        size = 0;
    }

    // Add (Insert)
    public boolean addRule(String rule) {
        if (size >= rules.length) return false;
        rules[size++] = rule;
        return true;
    }

    // Display
    public void displayRules() {
        System.out.println("--- [Array] Active Detection Rules (" + size + ") ---");
        for (int i = 0; i < size; i++) {
            System.out.println("  [" + i + "] " + rules[i]);
        }
    }

    // Search
    public int searchRule(String keyword) {
        for (int i = 0; i < size; i++) {
            if (rules[i].toLowerCase().contains(keyword.toLowerCase())) return i;
        }
        return -1;
    }

    // Update
    public boolean updateRule(int index, String newRule) {
        if (index < 0 || index >= size) return false;
        rules[index] = newRule;
        return true;
    }

    // Delete
    public boolean deleteRule(int index) {
        if (index < 0 || index >= size) return false;
        for (int i = index; i < size - 1; i++) {
            rules[i] = rules[i + 1];
        }
        rules[--size] = null;
        return true;
    }
}