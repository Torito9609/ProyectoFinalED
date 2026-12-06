package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Prueba del catálogo de piezas: la regla contra el bloqueo mutuo (sección 18 de {@code CLAUDE.md}). */
@DisplayName("Catálogo")
class CatalogoTest {

    @Test
    @DisplayName("toda ruta visita los tipos de máquina en el orden del enum, sin repetir")
    void rutasEnOrden() {
        for (TipoPieza pieza : TipoPieza.values()) {
            List<Etapa> ruta = pieza.ruta();
            for (int i = 1; i < ruta.size(); i++) {
                assertTrue(ruta.get(i - 1).tipoMaquina().ordinal() < ruta.get(i).tipoMaquina().ordinal(),
                        pieza + " rompe el orden en la etapa " + i);
            }
        }
    }
}
