package com.vatan.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
    }

    private InputHandler handlerFor(String text) {
        return new InputHandler(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void gecerliSecimKabulEdilir() {
        InputHandler ih = handlerFor("2\n");
        assertEquals(2, ih.secimAl(1, 3));
    }

    @Test
    void sayiDisiVeAralikDisiGirdilerCokmedenTekrarSorulur() {
        InputHandler ih = handlerFor("abc\n\n0\n-5\n99\n 3 \n");
        assertEquals(3, ih.secimAl(1, 3));
    }

    @Test
    void eofDurumundaInputClosedExceptionFirlatilir() {
        InputHandler ih = handlerFor("");
        assertThrows(InputHandler.InputClosedException.class, () -> ih.secimAl(1, 3));
    }

    @Test
    void tamSayiOkuHataliGirdideVarsayilaniDoner() {
        InputHandler ih = handlerFor("metin\n15\n");
        assertEquals(-1, ih.tamSayiOku(-1));
        assertEquals(15, ih.tamSayiOku(-1));
    }

    @Test
    void satirOkuEofDurumundaBosStringDoner() {
        InputHandler ih = handlerFor("");
        assertEquals("", ih.satirOku());
    }
}
