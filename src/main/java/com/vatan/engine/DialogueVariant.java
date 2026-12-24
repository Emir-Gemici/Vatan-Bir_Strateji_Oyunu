package com.vatan.engine;

/**
 * Oyuncunun önceki kararlarına veya karakter güven seviyesine göre diyaloğa eklenen tepki satırı.
 */
public class DialogueVariant {
    private String requiredFlag;
    private String requiredRelationshipId;
    private Integer minTrust;
    private Integer maxTrust;
    private String extraText;

    public DialogueVariant() {
    }

    public boolean matches(ScenarioState state) {
        if (state == null || extraText == null || extraText.isBlank()) {
            return false;
        }
        if (requiredFlag != null && !requiredFlag.isBlank() && !state.hasFlag(requiredFlag)) {
            return false;
        }
        if (requiredRelationshipId != null && !requiredRelationshipId.isBlank()) {
            int trust = state.getRelationship(requiredRelationshipId);
            if (minTrust != null && trust < minTrust) return false;
            if (maxTrust != null && trust > maxTrust) return false;
        }
        return true;
    }

    public String getRequiredFlag() { return requiredFlag; }
    public void setRequiredFlag(String requiredFlag) { this.requiredFlag = requiredFlag; }
    public String getRequiredRelationshipId() { return requiredRelationshipId; }
    public void setRequiredRelationshipId(String requiredRelationshipId) { this.requiredRelationshipId = requiredRelationshipId; }
    public Integer getMinTrust() { return minTrust; }
    public void setMinTrust(Integer minTrust) { this.minTrust = minTrust; }
    public Integer getMaxTrust() { return maxTrust; }
    public void setMaxTrust(Integer maxTrust) { this.maxTrust = maxTrust; }
    public String getExtraText() { return extraText; }
    public void setExtraText(String extraText) { this.extraText = extraText; }
}
