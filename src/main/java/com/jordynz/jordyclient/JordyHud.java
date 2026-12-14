package com.jordynz.jordyclient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class JordyHud {
    private static String paymentText = "";
    private static long paymentShownAt = 0L;

    private JordyHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(JordyClientMod.MOD_ID, "overlay"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    int y = 18;
                    for (String line : JordyHudText.lines()) {
                        graphics.text(client.font, Component.literal(line), 12, y, 0xFFFFFFFF, true);
                        y += 14;
                    }

                    if (paymentText.isEmpty()) return;
                    long age = System.currentTimeMillis() - paymentShownAt;
                    if (age > 3500) {
                        paymentText = "";
                        return;
                    }
                    int x = client.getWindow().getGuiScaledWidth() - 220;
                    int noticeY = 24;
                    graphics.fill(x - 8, noticeY - 7, x + 205, noticeY + 34, 0xDD241B35);
                    graphics.fill(x - 8, noticeY - 7, x - 4, noticeY + 34, 0xFFB56BFF);
                    graphics.text(client.font, Component.literal("PAYMENT RECEIVED"), x, noticeY, 0xFFE4C8FF, true);
                    graphics.text(client.font, Component.literal(paymentText), x, noticeY + 15, 0xFFFFFFFF, true);
                }
        );
    }

    public static void showPayment(String username, long amount) {
        paymentText = username + " paid you " + String.format("%,d", amount);
        paymentShownAt = System.currentTimeMillis();
    }
}
