package cl.duoc.tcgvault.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglaLimiteColeccionistaTest {

    @Test
    void permiteAgregarCuandoQuedanCupos() {
        assertDoesNotThrow(() -> ReglaLimiteColeccionista.validar(0, "Camila Rojas"));
        assertDoesNotThrow(() -> ReglaLimiteColeccionista.validar(2, "Matías Herrera"));
    }

    @Test
    void rechazaLaCuartaCartaConUnMensajeQueExplicaElMotivo() {
        LimiteColeccionistaException error = assertThrows(
                LimiteColeccionistaException.class,
                () -> ReglaLimiteColeccionista.validar(3, "Camila Rojas"));

        assertTrue(error.getMessage().contains("Camila Rojas"));
        assertTrue(error.getMessage().contains("límite es de 3"));
        assertTrue(error.getMessage().contains("R2"));
    }

    @Test
    void elLimiteEsTres() {
        assertEquals(3, ReglaLimiteColeccionista.LIMITE);
    }

    @Test
    void rechazaCantidadNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> ReglaLimiteColeccionista.validar(-1, "Camila Rojas"));
    }
}
