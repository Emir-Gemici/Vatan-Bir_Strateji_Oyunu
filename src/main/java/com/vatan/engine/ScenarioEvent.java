package com.vatan.engine;

import java.util.ArrayList;
import java.util.List;

public class ScenarioEvent {
    private String id;
    private String title;
    private String speaker;
    private String focusRegion;
    private String historicalDate;
    private String historicalNote;
    private String text;
    private String audio;
    private ScenarioCondition condition;
    private boolean criticalEvent;
    private List<DialogueVariant> dialogueVariants = new ArrayList<>();
    private List<ScenarioChoice> choices = new ArrayList<>();

    public ScenarioEvent() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSpeaker() { return speaker; }
    public void setSpeaker(String speaker) { this.speaker = speaker; }
    public String getFocusRegion() { return focusRegion; }
    public void setFocusRegion(String focusRegion) { this.focusRegion = focusRegion; }
    public String getHistoricalDate() { return historicalDate; }
    public void setHistoricalDate(String historicalDate) { this.historicalDate = historicalDate; }
    public String getHistoricalNote() { return historicalNote; }
    public void setHistoricalNote(String historicalNote) { this.historicalNote = historicalNote; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getAudio() { return audio; }
    public void setAudio(String audio) { this.audio = audio; }
    public ScenarioCondition getCondition() { return condition; }
    public void setCondition(ScenarioCondition condition) { this.condition = condition; }
    public boolean isCriticalEvent() { return criticalEvent; }
    public void setCriticalEvent(boolean criticalEvent) { this.criticalEvent = criticalEvent; }
    public List<DialogueVariant> getDialogueVariants() { return dialogueVariants; }
    public void setDialogueVariants(List<DialogueVariant> dialogueVariants) { this.dialogueVariants = dialogueVariants == null ? new ArrayList<>() : dialogueVariants; }
    public List<ScenarioChoice> getChoices() { return choices; }
    public void setChoices(List<ScenarioChoice> choices) { this.choices = choices == null ? new ArrayList<>() : choices; }
}
