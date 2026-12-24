package com.vatan.engine;

public class StatDefinition {
    private String id;
    private String label;
    private int initial;
    private int min;
    private int max;
    private boolean inverted;

    public StatDefinition() {
    }

    public StatDefinition(String id, String label, int initial, int min, int max, boolean inverted) {
        this.id = id;
        this.label = label;
        this.initial = initial;
        this.min = min;
        this.max = max;
        this.inverted = inverted;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public int getInitial() { return initial; }
    public void setInitial(int initial) { this.initial = initial; }
    public int getMin() { return min; }
    public void setMin(int min) { this.min = min; }
    public int getMax() { return max; }
    public void setMax(int max) { this.max = max; }
    public boolean isInverted() { return inverted; }
    public void setInverted(boolean inverted) { this.inverted = inverted; }
}
