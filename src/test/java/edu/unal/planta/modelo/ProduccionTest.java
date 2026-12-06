package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.unal.planta.modelo.comandos.CambiarPiezaSeleccionada;
import edu.unal.planta.modelo.comandos.PararOArrancarMaquina;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del recorrido de las piezas por las máquinas (paso 5b, E3-7).
 *
 * <p>Usan el eje, que va TORNO (4 ticks) → HORNO (3 ticks), y el modo manual para que no aparezcan
 * fallos al azar mientras la pieza trabaja.</p>
 */
@DisplayName("Producción de piezas")
class ProduccionTest {

    private static final int TORNO = 1;
    private static final int HORNO = 4;

    @Test
    @DisplayName("una pieza hace su ruta completa, gasta su material y llega a la bodega")
    void rutaCompleta() {
        Planta planta = plantaConEje();

        planta.tick();
        assertTrue(planta.maquina(TORNO).ocupada(), "el eje entra al torno");
        assertEquals(60, planta.maquina(TORNO).carga(), "con la carga de su etapa");
        assertEquals(18, planta.existencias(Material.METAL), "gasta 2 de metal");

        for (int i = 0; i < 7; i++) {
            planta.tick();
        }
        assertEquals(TipoPieza.EJE, planta.bodega().get(0));
        assertEquals(0, planta.maquina(HORNO).carga(), "el horno queda libre, en carga 0");
    }

    @Test
    @DisplayName("si la máquina siguiente no está disponible, la pieza espera ocupando la actual")
    void esperaLaSiguienteMaquina() {
        Planta planta = plantaConEje();
        planta.ejecutar(new PararOArrancarMaquina(planta.maquina(HORNO)));

        for (int i = 0; i < 10; i++) {
            planta.tick();
        }
        List<PiezaEnProceso> piezas = planta.piezasEnProceso();
        assertEquals(1, piezas.size(), "el torno sigue ocupado: no entra otra pieza");
        assertEquals(TORNO, piezas.get(0).indiceMaquina());
        assertEquals(0, piezas.get(0).ticksRestantes(), "terminó en el torno y espera el horno");
        assertTrue(planta.bodega().isEmpty());
    }

    @Test
    @DisplayName("una máquina sin pieza no falla")
    void sinPiezaNoFalla() {
        Planta planta = new Planta(7);
        for (int i = 0; i < 300; i++) {
            planta.tick();
        }
        assertEquals(0, planta.numeroFallos());
    }

    /** Una planta en modo manual que fabrica ejes. */
    private static Planta plantaConEje() {
        Planta planta = new Planta(7);
        planta.cambiarModo(ModoSimulacion.MANUAL);
        planta.ejecutar(new CambiarPiezaSeleccionada(planta, TipoPieza.EJE));
        return planta;
    }
}
