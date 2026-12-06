package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del impuesto y del costo creciente de las fábricas nuevas (E3-10). */
@DisplayName("Impuesto y fábricas nuevas")
class ImpuestoYFabricasTest {

    @Test
    @DisplayName("cada 30 ticks la fábrica paga impuesto por cada máquina")
    void impuesto() {
        Planta planta = new Planta(7);
        planta.cambiarModo(ModoSimulacion.MANUAL); // sin mano de obra: solo se cobra el impuesto
        for (int i = 0; i < 29; i++) {
            planta.tick();
        }
        assertEquals(ConfiguracionPlanta.PRESUPUESTO_INICIAL, planta.caja(), "todavía no paga");

        planta.tick();
        assertEquals(ConfiguracionPlanta.PRESUPUESTO_INICIAL - 6 * ConfiguracionPlanta.IMPUESTO_POR_MAQUINA, planta.caja());
    }

    @Test
    @DisplayName("cada fábrica nueva cuesta el doble, hasta que el costo alcanza al presupuesto")
    void costoSeDuplica() {
        Organizacion organizacion = new Organizacion(7);
        long presupuesto = ConfiguracionPlanta.PRESUPUESTO_INICIAL;

        assertEquals(presupuesto - 50_000, organizacion.crearCompania("Planta 1").caja());
        assertEquals(presupuesto - 100_000, organizacion.crearCompania("Planta 2").caja());
        while (organizacion.costoNuevaFabrica() < presupuesto) {
            organizacion.crearCompania("Planta " + organizacion.companias().size());
        }
        assertThrows(IllegalStateException.class, () -> organizacion.crearCompania("Una más"));
    }
}
