package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del almacén de materiales de una fábrica (E3-5). */
@DisplayName("Almacén de materiales")
class AlmacenTest {

    @Test
    @DisplayName("comprar cobra de la caja y suma al almacén")
    void compra() {
        Planta planta = new Planta(7);
        long caja = planta.caja();

        planta.comprarMaterial(Material.METAL, 10);

        assertEquals(30, planta.existencias(Material.METAL));
        assertEquals(caja - 10 * Material.METAL.precio(), planta.caja());
    }

    @Test
    @DisplayName("no se puede pasar del tope del almacén")
    void tope() {
        Planta planta = new Planta(7);
        long caja = planta.caja();

        assertThrows(IllegalStateException.class, () -> planta.comprarMaterial(Material.METAL, 31));
        assertEquals(20, planta.existencias(Material.METAL));
        assertEquals(caja, planta.caja());
    }
}
