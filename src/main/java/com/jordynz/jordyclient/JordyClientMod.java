
package com.jordynz.jordyclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class JordyClientMod implements ClientModInitializer {
    public static final String MOD_ID = "jordyclient";
    public static final BalanceTracker BALANCE = new BalanceTracker();
    public static final AuctionTracker AUCTIONS = new AuctionTracker();

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        openMenuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.jordyclient.open_menu",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_J,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new JordyScreen());
                }
            }
        });

        ChatListener.register();
        JordyHud.register();
    }

    public static void runCommand(String command) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null || client.getConnection() == null) {
            return;
        }

        String clean = command.startsWith("/")
                ? command.substring(1)
                : command;

        client.getConnection().sendCommand(clean);
    }

    public static void notifyPlayer(String message) {
        Minecraft client = Minecraft.getInstance();

        if (client.gui != null) {
            client.gui.chatListener().handleSystemMessage(
                    Component.literal("[Jordy Client] " + message),
                    false
            );
        }
    }
}
