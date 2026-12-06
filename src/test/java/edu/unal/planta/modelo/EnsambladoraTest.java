package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.unal.planta.modelo.comandos.CambiarPiezaSeleccionada;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de la ensambladora y sus líneas (E3-9). */
@DisplayName("Ensambladora")
class EnsambladoraTest {

    @Test
    @DisplayName("arma el producto cuando están sus piezas, y lo vende al terminar")
    void armaYVende() {
        LineaEnsamble linea = new LineaEnsamble();
        linea.cambiarProducto(TipoProducto.VENTILADOR);
        linea.recibir(List.of(TipoPieza.CARCASA, TipoPieza.EJE));
        assertTrue(linea.tick().isEmpty(), "falta la placa: no empieza");

        linea.recibir(List.of(TipoPieza.PLACA));
        assertTrue(linea.tick().isEmpty(), "empieza: tarda 3 ticks");
        assertEquals(0, linea.inventario().get(TipoPieza.EJE), "descuenta las piezas");
        assertTrue(linea.tick().isEmpty());
        assertTrue(linea.tick().isEmpty());
        assertEquals(List.of(TipoProducto.VENTILADOR), linea.tick(), "al tercer tick se vende");
        assertEquals(1, linea.vendidos().get(TipoProducto.VENTILADOR));
    }

    @Test
    @DisplayName("un producto de 0 ticks se vende en el mismo tick")
    void ventaDirecta() {
        LineaEnsamble linea = new LineaEnsamble();
        linea.cambiarProducto(TipoProducto.TORNILLOS_AL_DETAL);
        linea.recibir(List.of(TipoPieza.TORNILLO));
        assertEquals(List.of(TipoProducto.TORNILLOS_AL_DETAL), linea.tick());
    }

    @Test
    @DisplayName("la venta entra a la caja de la compañía dueña de la línea")
    void ventaEntraALaCaja() {
        Organizacion organizacion = new Organizacion(7);
        organizacion.cambiarModo(ModoSimulacion.MANUAL);
        Planta norte = organizacion.compania(0);
        norte.cambiarUmbralCamion(1);
        norte.ejecutar(new CambiarPiezaSeleccionada(norte, TipoPieza.TORNILLO));
        organizacion.cambiarProducto(0, TipoProducto.TORNILLOS_AL_DETAL);

        for (int i = 0; i < 100 && norte.ingresos() == 0; i++) {
            organizacion.tick();
        }
        assertEquals(TipoProducto.TORNILLOS_AL_DETAL.precio(), norte.ingresos());
        assertEquals(0, organizacion.compania(1).ingresos(), "las otras compañías no cobran");
    }
}
