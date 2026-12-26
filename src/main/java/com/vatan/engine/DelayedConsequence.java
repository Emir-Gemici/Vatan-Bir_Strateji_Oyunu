package com.vatan.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Önceki bir kararın belirli tur sonra sahneye düşen gecikmeli sonucu ("Geçmişin Yankısı").
 */
public class DelayedConsequence {
    private String id;
    private int afterTurns = 2;
    private int originTurn;
    private int triggerTurn;
    private String speaker;
    private String title;
    private String text;
    private Map<String, Integer> statChanges = new HashMap<>();
    private Map<String, Integer> regionChanges = new HashMap<>();
    private Map<String, Integer> relationshipChanges = new HashMap<>();
    private List<String> setFlags = new ArrayList<>();

    public DelayedConsequence() {
    }

    public DelayedConsequence copyWithTriggerTurn(int turn) {
        return copyWithTurns(this.originTurn, turn);
    }

    public DelayedConsequence copyWithTurns(int originTurn, int triggerTurn) {
        DelayedConsequence c = new DelayedConsequence();
        c.id = this.id;
        c.afterTurns = this.afterTurns;
        c.originTurn = originTurn;
        c.triggerTurn = triggerTurn;
        c.speaker = this.speaker;
        c.title = this.title;
        c.text = this.text;
        c.statChanges = new HashMap<>(this.statChanges);
        c.regionChanges = new HashMap<>(this.regionChanges);
        c.relationshipChanges = new HashMap<>(this.relationshipChanges);
        c.setFlags = new ArrayList<>(this.setFlags);
        return c;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getAfterTurns() { return afterTurns; }
    public void setAfterTurns(int afterTurns) { this.afterTurns = afterTurns; }
    public int getOriginTurn() { return originTurn; }
    public void setOriginTurn(int originTurn) { this.originTurn = originTurn; }
    public int getTriggerTurn() { return triggerTurn; }
    public void setTriggerTurn(int triggerTurn) { this.triggerTurn = triggerTurn; }
    public String getSpeaker() { return speaker; }
    public void setSpeaker(String speaker) { this.speaker = speaker; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public Map<String, Integer> getStatChanges() { return statChanges; }
    public void setStatChanges(Map<String, Integer> statChanges) { this.statChanges = statChanges == null ? new HashMap<>() : statChanges; }
    public Map<String, Integer> getRegionChanges() { return regionChanges; }
    public void setRegionChanges(Map<String, Integer> regionChanges) { this.regionChanges = regionChanges == null ? new HashMap<>() : regionChanges; }
    public Map<String, Integer> getRelationshipChanges() { return relationshipChanges; }
    public void setRelationshipChanges(Map<String, Integer> relationshipChanges) { this.relationshipChanges = relationshipChanges == null ? new HashMap<>() : relationshipChanges; }
    public List<String> getSetFlags() { return setFlags; }
    public void setSetFlags(List<String> setFlags) { this.setFlags = setFlags == null ? new ArrayList<>() : setFlags; }
}
