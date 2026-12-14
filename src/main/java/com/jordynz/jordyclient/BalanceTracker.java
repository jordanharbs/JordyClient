package com.jordynz.jordyclient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BalanceTracker {
    private static final Pattern NUMBER = Pattern.compile("(?i)(?:\\$\\s*)?([0-9][0-9,]*(?:\\.[0-9]+)?\\s*[kmb]?)");
    private long balance = -1;
    private long receivedToday = 0;
    private long spentToday = 0;
    private String lastUpdated = "Waiting for /bal";

    public void requestBalance() {
        JordyClientMod.runCommand("bal");
        lastUpdated = "Requested /bal - waiting for server response";
    }

    public void acceptBalanceLine(String text) {
        String lower = text.toLowerCase();
        if (!(lower.contains("balance") || lower.contains("bal:") || lower.contains("your money"))) return;
        Matcher matcher = NUMBER.matcher(text);
        if (matcher.find()) {
            long parsed = parseAmount(matcher.group(1));
            if (parsed >= 0) {
                balance = parsed;
                lastUpdated = "Updated from server chat";
            }
        }
    }

    public void recordPayment(long amount) {
        if (amount > 0) receivedToday += amount;
    }

    public long getBalance() { return balance; }
    public long getReceivedToday() { return receivedToday; }
    public long getSpentToday() { return spentToday; }
    public long getNetToday() { return receivedToday - spentToday; }
    public String getLastUpdated() { return lastUpdated; }

    public static long parseAmount(String input) {
        try {
            String s = input.toLowerCase().replace(",", "").replace("$", "").trim();
            double multiplier = 1;
            if (s.endsWith("k")) { multiplier = 1_000; s = s.substring(0, s.length() - 1).trim(); }
            else if (s.endsWith("m")) { multiplier = 1_000_000; s = s.substring(0, s.length() - 1).trim(); }
            else if (s.endsWith("b")) { multiplier = 1_000_000_000; s = s.substring(0, s.length() - 1).trim(); }
            return (long) (Double.parseDouble(s) * multiplier);
        } catch (Exception ignored) {
            return -1;
        }
    }

    public String formattedBalance() {
        return balance < 0 ? "Not loaded" : String.format("%,d", balance);
    }
}
