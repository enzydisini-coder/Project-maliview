package com.maliview.config;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public final class LodDistanceSlider extends AbstractSliderButton {
    private static final int MIN = 8;
    private static final int MAX = 4096;

    public LodDistanceSlider(int x, int y, int width, int height) {
        super(x, y, width, height,
            Component.empty(),
            normalize(MaliViewConfig.lodDistance));
        updateMessage();
    }

    private static double normalize(int distance) {
        int safe = Math.max(MIN, Math.min(MAX, distance));
        return (double) (safe - MIN) / (MAX - MIN);
    }

    private int distance() {
        return MIN + (int) Math.round(value * (MAX - MIN));
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(
            "LOD Distance: " + distance() + " blocks"
        ));
    }

    @Override
    protected void applyValue() {
        MaliViewConfig.lodDistance = distance();
        MaliViewConfig.save();
    }
}
