package edu.unal.planta.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de {@link Grafo}: los cinco casos del plan (sección 19 de {@code CLAUDE.md}).
 *
 * <p>El grafo de prueba es un cuadrado con dos caminos de 0 a 3, los dos de costo 2:</p>
 * <pre>
 *   0 ──1── 1
 *   │       │
 *   1       1
 *   │       │
 *   2 ──1── 3        4 (aislado)
 * </pre>
 */
@DisplayName("Grafo")
class GrafoTest {

    private Grafo grafo;
    private int calle0a1;

    @BeforeEach
    void crearCuadrado() {
        grafo = new Grafo(5);
        calle0a1 = grafo.agregarCalle(0, 1, 1);
        grafo.agregarCalle(1, 3, 1);
        grafo.agregarCalle(0, 2, 1);
        grafo.agregarCalle(2, 3, 1);
    }

    @Test
    @DisplayName("encuentra el camino más barato aunque tenga más calles")
    void caminoEnGrafoPequeno() {
        grafo.agregarCalle(0, 3, 5); // directo, pero más caro que dar la vuelta (2)
        assertEquals(List.of(0, 1, 3), grafo.caminoMasCorto(0, 3));
    }

    @Test
    @DisplayName("con dos caminos del mismo costo elige siempre el mismo")
    void empateDeterminista() {
        assertEquals(List.of(0, 1, 3), grafo.caminoMasCorto(0, 3));
        assertEquals(List.of(0, 1, 3), grafo.caminoMasCorto(0, 3));
    }

    @Test
    @DisplayName("subir el peso de una calle cambia la ruta")
    void cambiarPesoCambiaLaRuta() {
        grafo.cambiarPeso(calle0a1, 10);
        assertEquals(List.of(0, 2, 3), grafo.caminoMasCorto(0, 3));
    }

    @Test
    @DisplayName("si el origen es el destino, el camino es solo ese nodo")
    void origenIgualADestino() {
        assertEquals(List.of(2), grafo.caminoMasCorto(2, 2));
    }

    @Test
    @DisplayName("si el destino no se puede alcanzar, el camino es vacío")
    void destinoInalcanzable() {
        assertTrue(grafo.caminoMasCorto(0, 4).isEmpty());
    }
}
