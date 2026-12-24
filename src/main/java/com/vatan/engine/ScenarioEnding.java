package com.vatan.engine;

public class ScenarioEnding {
    private String id;
    private String title;
    private String rank;
    private String tone = "NEUTRAL";
    private String text;
    private ScenarioCondition condition;

    public ScenarioEnding() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }
    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public ScenarioCondition getCondition() { return condition; }
    public void setCondition(ScenarioCondition condition) { this.condition = condition; }
}
