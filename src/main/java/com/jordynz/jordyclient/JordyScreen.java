package com.jordynz.jordyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class JordyScreen extends Screen {
    private enum Page { MESSAGES, BALANCE, RTP, TEXT, AUCTIONS, PACKS }

    private Page page = Page.MESSAGES;
    private EditBox usernameBox;
    private EditBox messageBox;
    private EditBox textBox;
    private EditBox itemBox;
    private EditBox minimumBox;
    private EditBox worthBox;
    private EditBox timerBox;
    private String selectedRegion = "East";
    private String status = "Ready";

    private static final String[] REGIONS = {
            "East", "West", "Oce", "Eu central", "Eu West", "Asia"
    };

    public JordyScreen() {
        super(Component.literal("Jordy Client"));
    }

    @Override
    protected void init() {
        int left = Math.max(12, (this.width - 760) / 2);
        int top = Math.max(12, (this.height - 470) / 2);
        int contentX = left + 185;
        int contentW = 550;

        // Navigation rail
        addNav(left + 12, top + 82, "Messages", Page.MESSAGES);
        addNav(left + 12, top + 118, "Balance", Page.BALANCE);
        addNav(left + 12, top + 154, "RTP", Page.RTP);
        addNav(left + 12, top + 190, "Text", Page.TEXT);
        addNav(left + 12, top + 226, "Auctions", Page.AUCTIONS);
        addNav(left + 12, top + 262, "Texture Packs", Page.PACKS);

        if (page == Page.MESSAGES) {
            usernameBox = new EditBox(this.font, contentX, top + 145, 230, 22, Component.literal("Username"));
            usernameBox.setHint(Component.literal("Online DonutSMP username"));
            messageBox = new EditBox(this.font, contentX, top + 185, contentW - 20, 22, Component.literal("Message"));
            messageBox.setHint(Component.literal("Type your message..."));
            addRenderableWidget(usernameBox);
            addRenderableWidget(messageBox);
            addRenderableWidget(Button.builder(Component.literal("SEND MESSAGE"), b -> {
                String user = usernameBox.getValue().trim();
                String msg = messageBox.getValue().trim();
                if (user.matches("[A-Za-z0-9_]{1,16}") && !msg.isBlank()) {
                    JordyClientMod.runCommand("msg " + user + " " + msg);
                    status = "Message command sent";
                    messageBox.setValue("");
                } else status = "Enter a valid username and message";
            }).bounds(contentX, top + 225, 150, 22).build());
        } else if (page == Page.BALANCE) {
            addRenderableWidget(Button.builder(Component.literal("REFRESH BALANCE  (/bal)"), b -> {
                JordyClientMod.BALANCE.requestBalance();
                status = "Waiting for /bal response";
            }).bounds(contentX, top + 145, 220, 22).build());
        } else if (page == Page.RTP) {
            addRenderableWidget(Button.builder(Component.literal("Region: " + selectedRegion + "  ▼"), b -> {
                int index = 0;
                for (int i = 0; i < REGIONS.length; i++) if (REGIONS[i].equals(selectedRegion)) index = i;
                selectedRegion = REGIONS[(index + 1) % REGIONS.length];
                b.setMessage(Component.literal("Region: " + selectedRegion + "  ▼"));
            }).bounds(contentX, top + 145, 180, 22).build());
            addRenderableWidget(Button.builder(Component.literal("RTP"), b -> {
                JordyClientMod.runCommand("rtp " + selectedRegion.toLowerCase().replace(" ", ""));
                status = "Sent /rtp " + selectedRegion;
            }).bounds(contentX, top + 180, 100, 22).build());
            addRenderableWidget(Button.builder(Component.literal("RTPQ"), b -> {
                JordyClientMod.runCommand("rtpq");
                status = "Sent /rtpq";
            }).bounds(contentX + 115, top + 180, 100, 22).build());
        } else if (page == Page.TEXT) {
            textBox = new EditBox(this.font, contentX, top + 145, 300, 22, Component.literal("Screen text"));
            textBox.setHint(Component.literal("Text to display on screen"));
            addRenderableWidget(textBox);
            addRenderableWidget(Button.builder(Component.literal("ADD HUD TEXT"), b -> {
                JordyHudText.add(textBox.getValue());
                status = "Text added to HUD";
                textBox.setValue("");
            }).bounds(contentX, top + 180, 140, 22).build());
            addRenderableWidget(Button.builder(Component.literal("CLEAR HUD TEXT"), b -> {
                JordyHudText.clear();
                status = "HUD text cleared";
            }).bounds(contentX + 150, top + 180, 140, 22).build());
        } else if (page == Page.AUCTIONS) {
            itemBox = field(contentX, top + 135, 250, "Item name / item ID");
            minimumBox = field(contentX, top + 165, 120, "Minimum bid");
            worthBox = field(contentX + 130, top + 165, 120, "Estimated worth");
            timerBox = field(contentX + 260, top + 165, 100, "Seconds");
            addRenderableWidget(itemBox);
            addRenderableWidget(minimumBox);
            addRenderableWidget(worthBox);
            addRenderableWidget(timerBox);
            addRenderableWidget(Button.builder(Component.literal("START STREAM TRACKER"), b -> {
                long min = parseLong(minimumBox.getValue(), 1);
                long worth = parseLong(worthBox.getValue(), 0);
                int seconds = (int) parseLong(timerBox.getValue(), 60);
                JordyClientMod.AUCTIONS.configure(itemBox.getValue(), min, worth, seconds);
                JordyClientMod.AUCTIONS.start();
                status = "Tracking payments for " + itemBox.getValue();
            }).bounds(contentX, top + 205, 190, 22).build());
            addRenderableWidget(Button.builder(Component.literal("STOP TRACKER"), b -> {
                JordyClientMod.AUCTIONS.stop();
                status = "Auction tracker stopped";
            }).bounds(contentX + 205, top + 205, 130, 22).build());
        } else if (page == Page.PACKS) {
            addRenderableWidget(Button.builder(Component.literal("CLOSE MENU"), b -> onClose())
                    .bounds(contentX, top + 145, 120, 22).build());
        }

        addRenderableWidget(Button.builder(Component.literal("CLOSE"), b -> onClose())
                .bounds(left + 650, top + 425, 90, 22).build());
    }

    private EditBox field(int x, int y, int width, String hint) {
        EditBox box = new EditBox(this.font, x, y, width, 22, Component.literal(hint));
        box.setHint(Component.literal(hint));
        return box;
    }

    private void addNav(int x, int y, String label, Page target) {
        addRenderableWidget(Button.builder(Component.literal((page == target ? "◆  " : "   ") + label), b -> {
            page = target;
            clearWidgets();
            init();
        }).bounds(x, y, 155, 26).build());
    }

    private static long parseLong(String value, long fallback) {
        try { return Long.parseLong(value.replace(",", "").trim()); }
        catch (Exception ignored) { return fallback; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int left = Math.max(12, (this.width - 760) / 2);
        int top = Math.max(12, (this.height - 470) / 2);
        int right = left + 760;
        int bottom = top + 470;

        graphics.fill(left, top, right, bottom, 0xF2181422);
        graphics.fill(left, top, right, top + 4, 0xFFB56BFF);
        graphics.fill(left, top + 4, left + 175, bottom, 0xFF21192D);
        graphics.fill(left + 175, top + 4, left + 178, bottom, 0xFF604078);

        graphics.text(this.font, "JORDY CLIENT", left + 18, top + 20, 0xFFE6CCFF, true);
        graphics.text(this.font, "26.3 FABRIC  •  CLIENT", left + 18, top + 39, 0xFFAA9AB8, true);

        String playerName = Minecraft.getInstance().player == null
                ? "Not in game" : Minecraft.getInstance().player.getGameProfile().name();
        graphics.text(this.font, "PLAYER  " + playerName, left + 195, top + 22, 0xFFFFFFFF, true);
        graphics.text(this.font, "PAGE  " + page.name(), left + 195, top + 48, 0xFFCAA1F5, true);

        switch (page) {
            case MESSAGES -> {
                graphics.text(this.font, "Send a private message", left + 195, top + 100, 0xFFFFFFFF, true);
                graphics.text(this.font, "The command is sent as /msg username message.", left + 195, top + 125, 0xFFB8AFC2, true);
            }
            case BALANCE -> {
                graphics.text(this.font, "YOUR DONUTSMP BALANCE", left + 195, top + 105, 0xFFFFFFFF, true);
                graphics.text(this.font, "$" + JordyClientMod.BALANCE.formattedBalance(), left + 195, top + 135, 0xFFE1B8FF, true);
                graphics.text(this.font, "Received today: +$" + String.format("%,d", JordyClientMod.BALANCE.getReceivedToday()), left + 195, top + 185, 0xFF80E6A2, true);
                graphics.text(this.font, "Net tracked today: $" + String.format("%,d", JordyClientMod.BALANCE.getNetToday()), left + 195, top + 205, 0xFFFFFFFF, true);
                graphics.text(this.font, JordyClientMod.BALANCE.getLastUpdated(), left + 195, top + 245, 0xFFB8AFC2, true);
            }
            case RTP -> {
                graphics.text(this.font, "QUICK TRAVEL", left + 195, top + 105, 0xFFFFFFFF, true);
                graphics.text(this.font, "Choose a region, then press RTP. RTPQ uses /rtpq.", left + 195, top + 125, 0xFFB8AFC2, true);
            }
            case TEXT -> {
                graphics.text(this.font, "HUD TEXT OVERLAYS", left + 195, top + 105, 0xFFFFFFFF, true);
                graphics.text(this.font, "Add text to your screen. Text is shown at the upper-left.", left + 195, top + 125, 0xFFB8AFC2, true);
            }
            case AUCTIONS -> {
                graphics.text(this.font, "STREAM PAYMENT TRACKER", left + 195, top + 100, 0xFFFFFFFF, true);
                graphics.text(this.font, "Tracks DonutSMP chat lines like: username paid you 1", left + 195, top + 120, 0xFFB8AFC2, true);
                graphics.text(this.font, "Tracker: " + (JordyClientMod.AUCTIONS.isRunning() ? "RUNNING" : "STOPPED"), left + 195, top + 245, 0xFFE1B8FF, true);
                graphics.text(this.font, "Item: " + JordyClientMod.AUCTIONS.getItemName(), left + 195, top + 265, 0xFFFFFFFF, true);
                graphics.text(this.font, "Minimum: $" + JordyClientMod.AUCTIONS.getMinimumBid() + "   Worth: $" + JordyClientMod.AUCTIONS.getEstimatedWorth(), left + 195, top + 285, 0xFFFFFFFF, true);
                int row = 0;
                for (AuctionTracker.Payment payment : JordyClientMod.AUCTIONS.getRecentPayments()) {
                    graphics.text(this.font, payment.username() + " paid $" + String.format("%,d", payment.amount()), left + 195, top + 320 + row * 15, 0xFFBFE8CB, true);
                    row++;
                    if (row >= 5) break;
                }
            }
            case PACKS -> {
                graphics.text(this.font, "TEXTURE PACKS", left + 195, top + 105, 0xFFFFFFFF, true);
                graphics.text(this.font, "Jordy Client does not modify pack files.", left + 195, top + 125, 0xFFB8AFC2, true);
                graphics.text(this.font, "Manage installed packs in Minecraft's Resource Packs menu.", left + 195, top + 145, 0xFFB8AFC2, true);
            }
        }

        graphics.text(this.font, "Status: " + status, left + 195, bottom - 26, 0xFFB8AFC2, true);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
