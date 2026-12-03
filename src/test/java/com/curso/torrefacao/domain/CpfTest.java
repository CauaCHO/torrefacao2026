package com.curso.torrefacao.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CpfTest {
    @Test
    void validaDigitosEPadronizaMascara() {
        assertEquals("52998224725", Cpf.normalizar("529.982.247-25"));
        assertEquals("52998224725", Cpf.normalizar("52998224725"));
        assertThrows(IllegalArgumentException.class, () -> Cpf.normalizar("529.982.247-26"));
        assertThrows(IllegalArgumentException.class, () -> Cpf.normalizar("00000000000"));
    }
}
