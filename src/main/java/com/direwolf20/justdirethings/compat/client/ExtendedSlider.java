package com.direwolf20.justdirethings.compat.client;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.text.DecimalFormat;

public class ExtendedSlider extends AbstractSliderButton {
    protected Component prefix;
    protected Component suffix;
    protected double minValue;
    protected double maxValue;
    protected double stepSize;
    protected boolean drawString;
    private final DecimalFormat format;

    public ExtendedSlider(int x, int y, int width, int height, Component prefix, Component suffix,
                          double minValue, double maxValue, double currentValue, double stepSize,
                          int precision, boolean drawString) {
        super(x, y, width, height, Component.empty(), 0D);
        this.prefix = prefix;
        this.suffix = suffix;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.stepSize = Math.abs(stepSize);
        this.drawString = drawString;
        this.format = new DecimalFormat(precision > 0 ? "0." + "0".repeat(precision) : "0");
        this.setValue(currentValue);
    }

    public ExtendedSlider(int x, int y, int width, int height, Component prefix, Component suffix,
                          double minValue, double maxValue, double currentValue, boolean drawString) {
        this(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, 1D, 0, drawString);
    }

    public double getValue() {
        return this.value * (maxValue - minValue) + minValue;
    }

    public long getValueLong() {
        return Math.round(this.getValue());
    }

    public int getValueInt() {
        return (int) Math.round(this.getValue());
    }

    public void setValue(double value) {
        this.value = this.snapToNearest((value - this.minValue) / (this.maxValue - this.minValue));
        this.updateMessage();
    }

    public String getValueString() {
        return this.format.format(this.getValue());
    }

    private double snapToNearest(double value) {
        if (stepSize <= 0D) return Math.max(0D, Math.min(1D, value));
        double actual = value * (maxValue - minValue) + minValue;
        double snapped = Math.round(actual / stepSize) * stepSize;
        return Math.max(0D, Math.min(1D, (snapped - minValue) / (maxValue - minValue)));
    }

    @Override
    protected void updateMessage() {
        if (this.drawString) {
            this.setMessage(Component.literal("").append(prefix).append(getValueString()).append(suffix));
        } else {
            this.setMessage(Component.empty());
        }
    }

    @Override
    protected void applyValue() {
        this.value = snapToNearest(this.value);
    }
}
