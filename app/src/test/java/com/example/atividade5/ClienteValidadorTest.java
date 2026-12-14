package com.example.atividade5;

import static org.junit.Assert.assertThrows;
import org.junit.Test;

public class ClienteValidadorTest {
    @Test public void aceitaFixoECelularComDdd() throws DadosInvalidosException {
        ClienteValidador.validar("Joana", "7133334444");
        ClienteValidador.validar("D'Ávila", "71900001111");
    }

    @Test public void rejeitaNomeEmBrancoENulo() {
        for (String nome : new String[] {null, "", "   "}) {
            assertThrows(DadosInvalidosException.class,
                    () -> ClienteValidador.validar(nome, "7133334444"));
        }
    }

    @Test public void rejeitaTelefoneCurtoLongoOuComLetras() {
        for (String tel : new String[] {null, "", "123456789", "123456789012", "123456789x"}) {
            assertThrows(DadosInvalidosException.class,
                    () -> ClienteValidador.validar("Joana", tel));
        }
    }
}
