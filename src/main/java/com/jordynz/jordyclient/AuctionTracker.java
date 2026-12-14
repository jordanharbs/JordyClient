package com.jordynz.jordyclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AuctionTracker {
    public record Payment(String username, long amount, long timeMillis) {}

    private final List<Payment> recentPayments = new ArrayList<>();
    private String itemName = "No item selected";
    private long minimumBid = 1;
    private long estimatedWorth = 0;
    private int timerSeconds = 60;
    private boolean running = false;

    public void configure(String item, long minimum, long worth, int seconds) {
        itemName = item == null || item.isBlank() ? "Unspecified item" : item.trim();
        minimumBid = Math.max(1, minimum);
        estimatedWorth = Math.max(0, worth);
        timerSeconds = Math.max(5, Math.min(3600, seconds));
    }

    public void start() {
        running = true;
        recentPayments.clear();
    }

    public void stop() { running = false; }

    public void onPayment(String username, long amount) {
        if (!running || amount <= 0) return;
        recentPayments.add(0, new Payment(username, amount, System.currentTimeMillis()));
        while (recentPayments.size() > 12) recentPayments.remove(recentPayments.size() - 1);
    }

    public boolean isRunning() { return running; }
    public String getItemName() { return itemName; }
    public long getMinimumBid() { return minimumBid; }
    public long getEstimatedWorth() { return estimatedWorth; }
    public int getTimerSeconds() { return timerSeconds; }
    public List<Payment> getRecentPayments() { return Collections.unmodifiableList(recentPayments); }
}
