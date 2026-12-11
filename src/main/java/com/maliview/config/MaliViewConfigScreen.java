package com.maliview.config;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MaliViewConfigScreen extends Screen {
    private enum Page {
        GENERAL, LOD, QUALITY, PERFORMANCE, VISUAL, ADVANCED
    }


    private static final Identifier LOGO =
        Identifier.fromNamespaceAndPath("maliview", "textures/gui/maliview_logo.png");

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX,
                                   int mouseY, float partialTick) {
        int w = g.guiWidth();
        int h = g.guiHeight();
        int pw = Math.min(640, w - 20);
        int px = (w - pw) / 2;
        int py = 8;

        g.fill(0, 0, w, h, 0xB8000000);
        g.fill(px, py, px + pw, h - 8, 0xF0120D0A);
        g.outline(px, py, pw, h - 16, 0xFF70401F);
        g.fill(px, py, px + pw, py + 4, 0xFFFF8A24);

        g.fill(px + 8, py + 8, px + 62, py + 62, 0xFF21150F);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO,
            px + 10, py + 10, 0.0F, 0.0F, 50, 50, 675, 675);

        g.text(minecraft.font, "MaliView", px + 72, py + 18, 0xFFFFA34D);
        g.text(minecraft.font, "MALI TERRAIN CONTROL CENTER",
            px + 72, py + 34, 0xFFD8C2AE);

        int sideX = px + 8;
        int sideY = py + 70;
        g.fill(sideX, sideY, sideX + 136, h - 48, 0xD91C1511);
        g.fill(px + 150, sideY, px + pw - 8, h - 48, 0xB51C1511);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private Page page = Page.GENERAL;
    private int left, right, panelWidth, rowY;

    public MaliViewConfigScreen() {
        super(Component.literal("MaliView Control Center"));
    }

    @Override
    protected void init() {
        clearWidgets();

        panelWidth = Math.min(640, width - 20);
        left = (width - panelWidth) / 2;
        right = left + 142;

        addButton(left, 16, panelWidth, 28,
                "MALIVIEW  |  CONTROL CENTER", null);

        String[] names = {
            "General", "LOD Distance", "Quality",
            "Performance", "Visual", "Advanced"
        };
        Page[] pages = Page.values();

        for (int i = 0; i < pages.length; i++) {
            final Page target = pages[i];
            String label = (page == target ? "> " : "   ") + names[i];
            addRenderableWidget(Button.builder(
                Component.literal(label),
                b -> {
                    page = target;
                    init();
                }
            ).bounds(left, 54 + i * 29, 132, 24).build());
        }

        int contentWidth = panelWidth - 148;
        addButton(right, 54, contentWidth, 27, pageTitle(), null);

        rowY = 91;
        addPageContent(right, contentWidth);

        addButton(left, height - 34, 132, 22, "Save Settings",
                MaliViewConfig::save);
        addButton(right, height - 34, contentWidth, 22, "Done",
                this::onClose);
    }

    private void addButton(int x, int y, int w, int h,
                           String text, Runnable action) {
        addRenderableWidget(Button.builder(
            Component.literal(text),
            b -> {
                if (action != null) {
                    action.run();
                    init();
                }
            }
        ).bounds(x, y, w, h).build());
    }

    private void setting(int x, int w, String name,
                         String value, Runnable action) {
        addButton(x, rowY, w, 25,
                name + "     < " + value + " >", action);
        rowY += 34;
    }

    private void addPageContent(int x, int w) {
        switch (page) {
            case GENERAL -> {
                setting(x, w, "LOD System", state(MaliViewConfig.lodEnabled),
                    () -> MaliViewConfig.lodEnabled = !MaliViewConfig.lodEnabled);
                addRenderableWidget(new LodDistanceSlider(x, rowY, w, 25));
                rowY += 34;
                setting(x, w, "Adaptive LOD",
                    state(MaliViewConfig.adaptiveLod),
                    () -> MaliViewConfig.adaptiveLod =
                        !MaliViewConfig.adaptiveLod);
            }
            case LOD -> {
                addRenderableWidget(new LodDistanceSlider(x, rowY, w, 25));
                rowY += 34;
                setting(x, w, "Update Rate",
                    Integer.toString(MaliViewConfig.updateRate),
                    () -> MaliViewConfig.updateRate =
                        MaliViewConfig.updateRate >= 4
                            ? 1 : MaliViewConfig.updateRate + 1);
            }
            case QUALITY -> {
                setting(x, w, "Terrain Detail", detailName(),
                    () -> MaliViewConfig.detailLevel =
                        (MaliViewConfig.detailLevel + 1) % 3);
                setting(x, w, "Terrain Fade",
                    state(MaliViewConfig.terrainFade),
                    () -> MaliViewConfig.terrainFade =
                        !MaliViewConfig.terrainFade);
            }
            case PERFORMANCE -> {
                setting(x, w, "Memory Budget",
                    MaliViewConfig.memoryBudgetMb + " MB",
                    () -> MaliViewConfig.memoryBudgetMb =
                        MaliViewConfig.memoryBudgetMb >= 512
                            ? 64 : MaliViewConfig.memoryBudgetMb + 64);
                setting(x, w, "Workload", workloadName(),
                    () -> MaliViewConfig.workloadMode =
                        (MaliViewConfig.workloadMode + 1) % 3);
                setting(x, w, "Adaptive LOD",
                    state(MaliViewConfig.adaptiveLod),
                    () -> MaliViewConfig.adaptiveLod =
                        !MaliViewConfig.adaptiveLod);
            }
            case VISUAL -> {
                setting(x, w, "Terrain Fade",
                    state(MaliViewConfig.terrainFade),
                    () -> MaliViewConfig.terrainFade =
                        !MaliViewConfig.terrainFade);
                setting(x, w, "Terrain Culling",
                    state(MaliViewConfig.terrainCulling),
                    () -> MaliViewConfig.terrainCulling =
                        !MaliViewConfig.terrainCulling);
            }
            case ADVANCED -> {
                setting(x, w, "Quality Profile",
                    profileName(), this::cycleProfile);
                addButton(x, rowY, w, 25,
                    "MaliView | Experimental Features", null);
            }
        }
    }

    private void cycleProfile() {
        int next = (MaliViewConfig.workloadMode + 1) % 3;
        MaliViewConfig.workloadMode = next;

        switch (next) {
            case 0 -> {
                MaliViewConfig.detailLevel = 0;
                MaliViewConfig.memoryBudgetMb = 128;
                MaliViewConfig.updateRate = 1;
            }
            case 1 -> {
                MaliViewConfig.detailLevel = 1;
                MaliViewConfig.memoryBudgetMb = 256;
                MaliViewConfig.updateRate = 2;
            }
            default -> {
                MaliViewConfig.detailLevel = 2;
                MaliViewConfig.memoryBudgetMb = 512;
                MaliViewConfig.updateRate = 4;
            }
        }
    }

    private String pageTitle() {
        return switch (page) {
            case GENERAL -> "Overview";
            case LOD -> "LOD Configuration";
            case QUALITY -> "Terrain Quality";
            case PERFORMANCE -> "Performance Control";
            case VISUAL -> "Visual Options";
            case ADVANCED -> "Profiles & Advanced";
        };
    }

    private String detailName() {
        return switch (MaliViewConfig.detailLevel) {
            case 0 -> "LOW";
            case 2 -> "HIGH";
            default -> "MEDIUM";
        };
    }

    private String workloadName() {
        return switch (MaliViewConfig.workloadMode) {
            case 0 -> "BATTERY";
            case 2 -> "QUALITY";
            default -> "BALANCED";
        };
    }

    private String profileName() {
        return workloadName();
    }

    private String state(boolean value) {
        return value ? "ON" : "OFF";
    }

    @Override
    public void onClose() {
        MaliViewConfig.save();
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }
}
