package com.vatan.gameplay;

import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AdvisorCouncilTest {

    @Test
    void tumBesBolumIcinUcDanismanTavsiyeUretir() {
        for (String id : new String[]{"ch1", "ch2", "ch3", "ch4", "ch5"}) {
            HudSnapshot snap = new HudSnapshot(
                    id, "Bölüm " + id, "Dönem", "TARIHSEL", 3, 15,
                    EraTheme.forChapter(id), WarMapLayout.profileForChapter(id), null, 0.72,
                    List.of(new HudSnapshot.StatSnapshot("ordu", "Ordu", 5, 0, 30, false)),
                    Map.of()
            );
            List<AdvisorCouncil.AdvisorOpinion> opinions = AdvisorCouncil.consult(
                    snap, "Kritik Karar", new String[]{"Seçenek A", "Seçenek B", "Seçenek C"}
            );
            assertEquals(3, opinions.size(), id + " için 3 danışman bekleniyor");
            for (AdvisorCouncil.AdvisorOpinion op : opinions) {
                assertFalse(op.name().isBlank());
                assertFalse(op.role().isBlank());
                assertTrue(op.advice().contains("Ordu"), "En zayıf stat tavsiyede belirtilmeli");
            }
        }
    }
}
