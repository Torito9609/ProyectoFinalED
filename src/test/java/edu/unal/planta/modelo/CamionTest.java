package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.unal.planta.modelo.comandos.CambiarPiezaSeleccionada;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del camión que viaja por el mapa con Dijkstra (E3-8). */
@DisplayName("Camión")
class CamionTest {

    private static final int FABRICA = 0;
    private static final int ENSAMBLADORA = 12;

    @Test
    @DisplayName("va a la ensambladora, descarga sus piezas y vuelve a la fábrica")
    void viajeCompleto() {
        Mapa mapa = new Mapa(7);
        Camion camion = new Camion();
        camion.salir(List.of(TipoPieza.EJE, TipoPieza.EJE), FABRICA, ENSAMBLADORA);

        viajarHastaLlegar(mapa, camion);
        assertEquals(ENSAMBLADORA, camion.nodoActual());
        assertEquals(List.of(TipoPieza.EJE, TipoPieza.EJE), camion.descargar(FABRICA));
        assertEquals(EstadoCamion.DE_REGRESO, camion.estado());

        viajarHastaLlegar(mapa, camion);
        assertEquals(FABRICA, camion.nodoActual());
        assertEquals(2, camion.piezasEntregadas());
    }

    @Test
    @DisplayName("dentro de una calle no recalcula: sigue hacia el mismo nodo y resta un tick")
    void recalculaSoloEnLosNodos() {
        Mapa mapa = new Mapa(7);
        Camion camion = new Camion();
        camion.salir(List.of(TipoPieza.EJE), FABRICA, ENSAMBLADORA);

        camion.mover(mapa);
        int calle = camion.calleActual();
        int siguiente = camion.nodoSiguiente();
        int ticks = camion.ticksRestantes();
        assertEquals(camion.ruta().get(1), siguiente, "entra en la primera calle del camino de Dijkstra");

        mapa.tick();
        camion.mover(mapa);
        assertEquals(calle, camion.calleActual());
        assertEquals(siguiente, camion.nodoSiguiente());
        assertEquals(ticks - 1, camion.ticksRestantes());
    }

    @Test
    @DisplayName("sale cuando la bodega llega al umbral, con las primeras piezas")
    void saleAlLlegarAlUmbral() {
        Organizacion organizacion = new Organizacion(7);
        organizacion.cambiarModo(ModoSimulacion.MANUAL);
        Planta planta = organizacion.compania(0);
        planta.cambiarUmbralCamion(2);
        planta.ejecutar(new CambiarPiezaSeleccionada(planta, TipoPieza.TORNILLO));

        for (int i = 0; i < 100 && planta.camion().estado() == EstadoCamion.EN_FABRICA; i++) {
            organizacion.tick();
        }
        assertEquals(EstadoCamion.DE_IDA, planta.camion().estado());
        assertEquals(List.of(TipoPieza.TORNILLO, TipoPieza.TORNILLO), planta.camion().carga());
        assertTrue(planta.bodega().isEmpty());
    }

    @Test
    @DisplayName("con umbral 0 el camión no sale nunca")
    void umbralCeroNoSale() {
        Organizacion organizacion = new Organizacion(7);
        organizacion.cambiarModo(ModoSimulacion.MANUAL);
        Planta planta = organizacion.compania(0);
        planta.cambiarUmbralCamion(0);
        planta.ejecutar(new CambiarPiezaSeleccionada(planta, TipoPieza.TORNILLO));

        for (int i = 0; i < 30; i++) {
            organizacion.tick();
        }
        assertEquals(EstadoCamion.EN_FABRICA, planta.camion().estado());
        assertTrue(planta.bodega().size() > 0);
    }

    /** Mueve el camión, con eventos de tráfico, hasta que llegue a su destino. */
    private static void viajarHastaLlegar(Mapa mapa, Camion camion) {
        for (int i = 0; i < 500; i++) {
            mapa.tick();
            if (camion.mover(mapa)) {
                return;
            }
        }
        throw new AssertionError("el camión no llegó en 500 ticks");
    }
}
