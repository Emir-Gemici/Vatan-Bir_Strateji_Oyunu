package com.vatan.gameplay;

/**
 * Her önemli kararın nedenini, etkilediği kişi/kurumları ve kısa/uzun vadeli
 * sonuçlarını izleyen nedensellik kaydı.
 */
public record CausalityEntry(
        int turn,
        String decisionTitle,
        String cause,
        String affectedEntities,
        String shortTerm,
        String longTermEcho
) {
    public String formatLine() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tur ").append(turn).append(" • ").append(decisionTitle);
        if (affectedEntities != null && !affectedEntities.isBlank()) {
            sb.append(" | Etkilenen: ").append(affectedEntities);
        }
        if (shortTerm != null && !shortTerm.isBlank()) {
            sb.append("\n   Kısa Vade: ").append(shortTerm);
        }
        if (longTermEcho != null && !longTermEcho.isBlank()) {
            sb.append("\n   Uzun Vade Yankısı: ").append(longTermEcho);
        }
        return sb.toString();
    }
}
