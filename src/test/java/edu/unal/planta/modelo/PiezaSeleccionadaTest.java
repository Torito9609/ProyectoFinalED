package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.unal.planta.modelo.comandos.CambiarPiezaSeleccionada;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Prueba de la pieza seleccionada y su comando deshacible (E3-6). */
@DisplayName("Pieza seleccionada")
class PiezaSeleccionadaTest {

    @Test
    @DisplayName("cambiar la pieza se apila, y deshacer vuelve a la anterior")
    void cambiarYDeshacer() {
        Planta planta = new Planta(7);
        assertNull(planta.piezaSeleccionada());

        planta.ejecutar(new CambiarPiezaSeleccionada(planta, TipoPieza.EJE));
        planta.ejecutar(new CambiarPiezaSeleccionada(planta, TipoPieza.PLACA));
        assertEquals(TipoPieza.PLACA, planta.piezaSeleccionada());

        planta.deshacer();
        assertEquals(TipoPieza.EJE, planta.piezaSeleccionada());
        planta.deshacer();
        assertNull(planta.piezaSeleccionada());
    }
}
