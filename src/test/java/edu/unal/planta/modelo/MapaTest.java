package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de {@link Mapa}: los casos del E3-3 (sección 19 de {@code CLAUDE.md}). */
@DisplayName("Mapa")
class MapaTest {

    @Test
    @DisplayName("la cuadrícula de 5 × 5 tiene 25 intersecciones y 40 calles")
    void cuadricula() {
        Mapa mapa = new Mapa(7);
        assertEquals(25, mapa.numeroNodos());
        assertEquals(40, mapa.numeroCalles());
        assertEquals(12, mapa.nodoEnsambladora());
    }

    @Test
    @DisplayName("un evento sube el costo de su calle y al vencer vuelve a 2")
    void eventoSubeYVuelve() {
        Mapa mapa = new Mapa(7);
        while (mapa.eventos().isEmpty()) {
            mapa.tick();
        }
        EventoVial evento = mapa.eventos().get(0);
        int calle = evento.idCalle();
        assertEquals(2 + evento.extra(), mapa.costo(calle));

        for (int i = evento.ticksRestantes(); i > 0; i--) {
            mapa.tick();
        }
        assertEquals(2, mapa.costo(calle));
    }

    @Test
    @DisplayName("la misma semilla produce los mismos eventos")
    void mismaSemillaMismosEventos() {
        assertEquals(costosDurante(new Mapa(7), 50), costosDurante(new Mapa(7), 50));
    }

    @Test
    @DisplayName("no se puede crear una fábrica cuando ya no queda lugar en el mapa")
    void limiteDeFabricas() {
        Organizacion organizacion = new Organizacion(7);
        int maximo = organizacion.mapa().maximoFabricas();
        for (int i = organizacion.companias().size(); i < maximo; i++) {
            organizacion.crearCompania("Planta " + i);
        }
        assertThrows(IllegalStateException.class, () -> organizacion.crearCompania("Una más"));
    }

    /** Costo de todas las calles en cada uno de los primeros {@code ticks} ticks. */
    private static List<Integer> costosDurante(Mapa mapa, int ticks) {
        List<Integer> costos = new ArrayList<>();
        for (int t = 0; t < ticks; t++) {
            mapa.tick();
            for (int calle = 0; calle < mapa.numeroCalles(); calle++) {
                costos.add(mapa.costo(calle));
            }
        }
        return costos;
    }
}
