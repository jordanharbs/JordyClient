package com.jordynz.jordyclient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public final class ChatListener {
    private static final Pattern PAYMENT = Pattern.compile(
            "(?i)^\\s*([A-Za-z0-9_]{1,16})\\s+paid you\\s+\\$?([0-9][0-9,]*(?:\\.[0-9]+)?\\s*[kmb]?).*$"
    );

    private ChatListener() {}

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((Component message, boolean overlay) -> {
            String line = message.getString();
            JordyClientMod.BALANCE.acceptBalanceLine(line);

            Matcher matcher = PAYMENT.matcher(line);
            if (matcher.matches()) {
                long amount = BalanceTracker.parseAmount(matcher.group(2));
                JordyClientMod.BALANCE.recordPayment(amount);
                JordyClientMod.AUCTIONS.onPayment(matcher.group(1), amount);
                JordyHud.showPayment(matcher.group(1), amount);
            }
        });
    }
}
