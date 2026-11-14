package com.myvisuals.setting;

public class SliderSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public SliderSetting(String name, String description, double defaultValue, double min, double max, double step) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public void setNormalized(double percent) {
        double clamped = Math.max(0.0, Math.min(1.0, percent));
        double raw = min + clamped * (max - min);
        double rounded = Math.round(raw / step) * step;
        this.value = Math.max(min, Math.min(max, rounded));
    }

    public double getNormalized() {
        if (max <= min) return 0.0;
        return (value - min) / (max - min);
    }

    public String getDisplayValue() {
        if (step == 1.0) {
            return String.valueOf(value.intValue());
        }
        return String.format(java.util.Locale.US, "%.1f", value);
    }
}
