package com.vatan.ui;

import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.gameplay.EndingEpilogueCatalog;
import com.vatan.gameplay.HistoricalComparison;

/** Resolves the actual outcome once. Display titles are not identifiers. */
public record ScenarioFinale(String chapterTitle, String title, String rank, String text,
                             String history, String alignment, String tribute,
                             EndingEpilogueCatalog.EpilogueEntry epilogue) {
    public static ScenarioFinale from(ScenarioDefinition chapter, ScenarioEnding ending,
                                      int historicalChoices, int totalChoices) {
        String id = chapter.getId();
        var en = StoryLocalization.translateEnding(id, ending.getId());
        String history = HistoricalComparison.realHistoryFor(id, chapter.getRealHistorySummary());
        return new ScenarioFinale(ChapterMetadataCatalog.get(id).title(),
                en == null || en.title().isBlank() ? ending.getTitle() : en.title(),
                en == null || en.rank().isBlank() ? ending.getRank() : en.rank(),
                en == null || en.text().isBlank() ? ending.getText() : en.text(),
                StoryLocalization.translateOverlayText("historicalSummaries", id, history),
                HistoricalComparison.alignmentLabel(historicalChoices, totalChoices),
                StoryLocalization.translateOverlayText("closingTributes", id, chapter.getClosingTribute()),
                EndingEpilogueCatalog.forEnding(id, ending.getId()));
    }
}
