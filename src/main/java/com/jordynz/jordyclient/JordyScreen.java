
package com.jordynz.jordyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class JordyScreen extends Screen {

    private enum Page {
        MESSAGES, BALANCE, RTP, TEXT, AUCTIONS, PACKS
    }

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
            "East", "West", "Oce",
            "Eu central", "Eu West", "Asia"
    };

    private static final int PURPLE = 0xFFB56BFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFAAA0B8;
    private static final int GREEN = 0xFF80E6A2;

    private static final int WIDTH = 760;
    private static final int HEIGHT = 470;

    private int left;
    private int top;
    private int contentX;

    public JordyScreen() {
        super(Component.literal("Jordy Client"));
    }

    @Override
    protected void init() {
        left = Math.max(12, (width - WIDTH) / 2);
        top = Math.max(12, (height - HEIGHT) / 2);
        contentX = left + 195;

        int navX = left + 12;
        int navY = top + 105;

        addNav(navX, navY, "Messages", Page.MESSAGES);
        addNav(navX, navY + 38, "Balance", Page.BALANCE);
        addNav(navX, navY + 76, "RTP", Page.RTP);
        addNav(navX, navY + 114, "Text", Page.TEXT);
        addNav(navX, navY + 152, "Auctions", Page.AUCTIONS);
        addNav(navX, navY + 190, "Texture Packs", Page.PACKS);

        switch (page) {

            case MESSAGES -> {
                usernameBox = field(
                        contentX, top + 155, 300,
                        "Online DonutSMP username"
                );

                messageBox = field(
                        contentX, top + 200, 500,
                        "Type your message..."
                );

                addRenderableWidget(usernameBox);
                addRenderableWidget(messageBox);

                addButton(
                        "SEND MESSAGE",
                        contentX, top + 245, 155,
                        b -> {
                            String user = usernameBox.getValue().trim();
                            String msg = messageBox.getValue().trim();

                            if (user.matches("[A-Za-z0-9_]{1,16}")
                                    && !msg.isBlank()) {

                                JordyClientMod.runCommand(
                                        "msg " + user + " " + msg
                                );

                                messageBox.setValue("");
                                status = "Message command sent";
                            } else {
                                status = "Enter a valid username and message";
                            }
                        }
                );
            }

            case BALANCE -> {
                addButton(
                        "REFRESH BALANCE",
                        contentX, top + 175, 190,
                        b -> {
                            JordyClientMod.BALANCE.requestBalance();
                            status = "Waiting for /bal response";
                        }
                );
            }

            case RTP -> {
                addButton(
                        "REGION: " + selectedRegion + "  ▼",
                        contentX, top + 160, 190,
                        b -> {
                            int index = 0;

                            for (int i = 0; i < REGIONS.length; i++) {
                                if (REGIONS[i].equals(selectedRegion)) {
                                    index = i;
                                    break;
                                }
                            }

                            selectedRegion =
                                    REGIONS[(index + 1) % REGIONS.length];

                            b.setMessage(Component.literal(
                                    "REGION: " + selectedRegion + "  ▼"
                            ));
                        }
                );

                addButton(
                        "RTP",
                        contentX, top + 205, 130,
                        b -> {
                            JordyClientMod.runCommand(
                                    "rtp " + selectedRegion
                                            .toLowerCase()
                                            .replace(" ", "")
                            );

                            status = "Sent RTP: " + selectedRegion;
                        }
                );

                addButton(
                        "RTPQ",
                        contentX + 145, top + 205, 130,
                        b -> {
                            JordyClientMod.runCommand("rtpq");
                            status = "Sent RTPQ";
                        }
                );
            }

            case TEXT -> {
                textBox = field(
                        contentX, top + 160, 350,
                        "Text to display on screen"
                );

                addRenderableWidget(textBox);

                addButton(
                        "ADD HUD TEXT",
                        contentX, top + 205, 150,
                        b -> {
                            if (!textBox.getValue().isBlank()) {
                                JordyHudText.add(textBox.getValue());
                                textBox.setValue("");
                                status = "HUD text added";
                            }
                        }
                );

                addButton(
                        "CLEAR HUD TEXT",
                        contentX + 165, top + 205, 150,
                        b -> {
                            JordyHudText.clear();
                            status = "HUD text cleared";
                        }
                );
            }

            case AUCTIONS -> {
                itemBox = field(
                        contentX, top + 150, 240,
                        "Item name / item ID"
                );

                minimumBox = field(
                        contentX, top + 190, 120,
                        "Minimum bid"
                );

                worthBox = field(
                        contentX + 135, top + 190, 120,
                        "Estimated worth"
                );

                timerBox = field(
                        contentX + 270, top + 190, 100,
                        "Seconds"
                );

                addRenderableWidget(itemBox);
                addRenderableWidget(minimumBox);
                addRenderableWidget(worthBox);
                addRenderableWidget(timerBox);

                addButton(
                        "START TRACKER",
                        contentX, top + 235, 165,
                        b -> {
                            long min = parseLong(
                                    minimumBox.getValue(), 1
                            );

                            long worth = parseLong(
                                    worthBox.getValue(), 0
                            );

                            int seconds = (int) parseLong(
                                    timerBox.getValue(), 60
                            );

                            JordyClientMod.AUCTIONS.configure(
                                    itemBox.getValue(),
                                    min,
                                    worth,
                                    seconds
                            );

                            JordyClientMod.AUCTIONS.start();
                            status = "Auction tracker started";
                        }
                );

                addButton(
                        "STOP TRACKER",
                        contentX + 180, top + 235, 150,
                        b -> {
                            JordyClientMod.AUCTIONS.stop();
                            status = "Auction tracker stopped";
                        }
                );
            }

            case PACKS -> {
                addButton(
                        "CLOSE MENU",
                        contentX, top + 170, 140,
                        b -> onClose()
                );
            }
        }

        addButton(
                "CLOSE",
                left + WIDTH - 105,
                top + HEIGHT - 40,
                85,
                b -> onClose()
        );
    }

    private void addButton(
            String label,
            int x,
            int y,
            int w,
            java.util.function.Consumer<Button> action
    ) {
        addRenderableWidget(
                Button.builder(
                        Component.literal(label),
                        action::accept
                ).bounds(x, y, w, 25).build()
        );
    }

    private EditBox field(
            int x, int y, int w, String hint
    ) {
        EditBox box = new EditBox(
                font, x, y, w, 25,
                Component.literal(hint)
        );

        box.setHint(Component.literal(hint));
        return box;
    }

    private void addNav(
            int x, int y, String label, Page target
    ) {
        boolean active = page == target;

        addRenderableWidget(
                Button.builder(
                        Component.literal(
                                (active ? "◆  " : "   ") + label
                        ),
                        b -> {
                            page = target;
                            clearWidgets();
                            init();
                        }
                )
                .bounds(x, y, 155, 30)
                .build()
        );
    }

    private static long parseLong(
            String value, long fallback
    ) {
        try {
            return Long.parseLong(
                    value.replace(",", "").trim()
            );
        } catch (Exception ignored) {
            return fallback;
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        int right = left + WIDTH;
        int bottom = top + HEIGHT;

        // Main background
        graphics.fill(
                left, top, right, bottom,
                0xF20D0B13
        );

        // Top purple accent
        graphics.fill(
                left, top, right, top + 4,
                PURPLE
        );

        // Sidebar
        graphics.fill(
                left, top + 4,
                left + 175, bottom,
                0xFF191421
        );

        // Sidebar divider
        graphics.fill(
                left + 175, top + 4,
                left + 177, bottom,
                0xFF654080
        );

        // Header
        graphics.fill(
                left + 177, top + 4,
                right, top + 75,
                0xFF17121F
        );

        // Header divider
        graphics.fill(
                left + 177, top + 75,
                right, top + 77,
                0xFF30233B
        );

        // Content panel
        graphics.fill(
                left + 188, top + 90,
                right - 15, bottom - 50,
                0xFF15111C
        );

        // Sidebar branding
        graphics.text(
                font, "JORDY",
                left + 18, top + 20,
                PURPLE, true
        );

        graphics.text(
                font, "CLIENT",
                left + 65, top + 20,
                WHITE, true
        );

        graphics.text(
                font, "26.3 FABRIC",
                left + 18, top + 43,
                MUTED, true
        );

        graphics.text(
                font, "NAVIGATION",
                left + 18, top + 83,
                0xFF887A98, true
        );

        // Header player information
        String playerName =
                Minecraft.getInstance().player == null
                        ? "Not in game"
                        : Minecraft.getInstance()
                                .player.getGameProfile().name();

        graphics.text(
                font, "Welcome, " + playerName,
                contentX, top + 22,
                WHITE, true
        );

        graphics.text(
                font, "JORDY CLIENT  /  " + page.name(),
                contentX, top + 45,
                PURPLE, true
        );

        // Page content
        switch (page) {

            case MESSAGES -> {
                heading(graphics, "MESSAGES", "Send private messages to players.");

                graphics.text(
                        font, "Enter a username and your message below.",
                        contentX, top + 125, MUTED, true
                );
            }

            case BALANCE -> {
                heading(graphics, "YOUR BALANCE", "DonutSMP account information.");

                graphics.text(
                        font,
                        "$" + JordyClientMod.BALANCE.formattedBalance(),
                        contentX, top + 145,
                        0xFFE1B8FF, true
                );

                graphics.text(
                        font,
                        "Received today: +$"
                                + String.format(
                                        "%,d",
                                        JordyClientMod.BALANCE.getReceivedToday()
                                ),
                        contentX, top + 220,
                        GREEN, true
                );

                graphics.text(
                        font,
                        "Net tracked today: $"
                                + String.format(
                                        "%,d",
                                        JordyClientMod.BALANCE.getNetToday()
                                ),
                        contentX, top + 245,
                        WHITE, true
                );

                graphics.text(
                        font,
                        JordyClientMod.BALANCE.getLastUpdated(),
                        contentX, top + 275,
                        MUTED, true
                );
            }

            case RTP -> {
                heading(graphics, "QUICK TRAVEL", "Choose where you want to teleport.");

                graphics.text(
                        font, "Select a region or use the RTPQ queue.",
                        contentX, top + 130,
                        MUTED, true
                );
            }

            case TEXT -> {
                heading(graphics, "HUD TEXT", "Create custom screen overlays.");

                graphics.text(
                        font, "Your text will appear on your Minecraft HUD.",
                        contentX, top + 130,
                        MUTED, true
                );
            }

            case AUCTIONS -> {
                heading(graphics, "AUCTION TRACKER", "Track incoming DonutSMP payments.");

                graphics.text(
                        font,
                        "Status: "
                                + (JordyClientMod.AUCTIONS.isRunning()
                                ? "RUNNING" : "STOPPED"),
                        contentX, top + 120,
                        PURPLE, true
                );

                graphics.text(
                        font,
                        "Item: " + JordyClientMod.AUCTIONS.getItemName(),
                        contentX, top + 145,
                        WHITE, true
                );

                graphics.text(
                        font,
                        "Minimum: $"
                                + JordyClientMod.AUCTIONS.getMinimumBid()
                                + "  Worth: $"
                                + JordyClientMod.AUCTIONS.getEstimatedWorth(),
                        contentX, top + 165,
                        MUTED, true
                );

                int row = 0;

                for (AuctionTracker.Payment payment :
                        JordyClientMod.AUCTIONS.getRecentPayments()) {

                    graphics.text(
                            font,
                            payment.username() + " paid $"
                                    + String.format(
                                            "%,d",
                                            payment.amount()
                                    ),
                            contentX,
                            top + 285 + row * 17,
                            GREEN,
                            true
                    );

                    row++;

                    if (row >= 5) break;
                }
            }

            case PACKS -> {
                heading(graphics, "TEXTURE PACKS", "Manage your installed resource packs.");

                graphics.text(
                        font,
                        "Use Minecraft's Resource Packs settings to enable or disable packs.",
                        contentX, top + 135,
                        MUTED, true
                );
            }
        }

        // Status bar
        graphics.fill(
                left + 177, bottom - 43,
                right, bottom,
                0xFF17121F
        );

        graphics.text(
                font, "STATUS  /  " + status,
                contentX, bottom - 27,
                MUTED, true
        );

        // IMPORTANT: Render widgets after backgrounds.
        super.extractRenderState(
                graphics, mouseX, mouseY, delta
        );
    }

    private void heading(
            GuiGraphicsExtractor graphics,
            String title,
            String subtitle
    ) {
        graphics.text(
                font, title,
                contentX, top + 105,
                WHITE, true
        );

        graphics.text(
                font, subtitle,
                contentX, top + 125,
                MUTED, true
        );
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
