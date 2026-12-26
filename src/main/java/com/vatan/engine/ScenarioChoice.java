package com.vatan.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScenarioChoice {
    private String text;
    private String resultTitle;
    private String resultText;
    private ScenarioCondition condition;
    private Map<String, Integer> statChanges = new HashMap<>();
    private Map<String, Integer> regionChanges = new HashMap<>();
    private Map<String, Integer> relationshipChanges = new HashMap<>();
    private List<String> setFlags = new ArrayList<>();
    private List<String> clearFlags = new ArrayList<>();
    private String setRoute;
    private String posture;
    private String primaryBenefitStat;
    private String primaryRiskStat;
    private String memoryNote;
    private DelayedConsequence delayedEffect;
    private boolean criticalDecision;
    private boolean historicalChoice;
    private boolean endGame;
    private String endingId;

    public ScenarioChoice() {
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getResultTitle() { return resultTitle; }
    public void setResultTitle(String resultTitle) { this.resultTitle = resultTitle; }
    public String getResultText() { return resultText; }
    public void setResultText(String resultText) { this.resultText = resultText; }
    public ScenarioCondition getCondition() { return condition; }
    public void setCondition(ScenarioCondition condition) { this.condition = condition; }
    public Map<String, Integer> getStatChanges() { return statChanges; }
    public void setStatChanges(Map<String, Integer> statChanges) { this.statChanges = statChanges == null ? new HashMap<>() : statChanges; }
    public Map<String, Integer> getRegionChanges() { return regionChanges; }
    public void setRegionChanges(Map<String, Integer> regionChanges) { this.regionChanges = regionChanges == null ? new HashMap<>() : regionChanges; }
    public Map<String, Integer> getRelationshipChanges() { return relationshipChanges; }
    public void setRelationshipChanges(Map<String, Integer> relationshipChanges) { this.relationshipChanges = relationshipChanges == null ? new HashMap<>() : relationshipChanges; }
    public List<String> getSetFlags() { return setFlags; }
    public void setSetFlags(List<String> setFlags) { this.setFlags = setFlags == null ? new ArrayList<>() : setFlags; }
    public List<String> getClearFlags() { return clearFlags; }
    public void setClearFlags(List<String> clearFlags) { this.clearFlags = clearFlags == null ? new ArrayList<>() : clearFlags; }
    public String getSetRoute() { return setRoute; }
    public void setSetRoute(String setRoute) { this.setRoute = setRoute; }
    public String getPosture() { return posture; }
    public void setPosture(String posture) { this.posture = posture; }
    public String getPrimaryBenefitStat() { return primaryBenefitStat; }
    public void setPrimaryBenefitStat(String primaryBenefitStat) { this.primaryBenefitStat = primaryBenefitStat; }
    public String getPrimaryRiskStat() { return primaryRiskStat; }
    public void setPrimaryRiskStat(String primaryRiskStat) { this.primaryRiskStat = primaryRiskStat; }
    public String getMemoryNote() { return memoryNote; }
    public void setMemoryNote(String memoryNote) { this.memoryNote = memoryNote; }
    public DelayedConsequence getDelayedEffect() { return delayedEffect; }
    public void setDelayedEffect(DelayedConsequence delayedEffect) { this.delayedEffect = delayedEffect; }
    public boolean isCriticalDecision() { return criticalDecision; }
    public void setCriticalDecision(boolean criticalDecision) { this.criticalDecision = criticalDecision; }
    public boolean isHistoricalChoice() { return historicalChoice; }
    public void setHistoricalChoice(boolean historicalChoice) { this.historicalChoice = historicalChoice; }
    public boolean isEndGame() { return endGame; }
    public void setEndGame(boolean endGame) { this.endGame = endGame; }
    public String getEndingId() { return endingId; }
    public void setEndingId(String endingId) { this.endingId = endingId; }
}
