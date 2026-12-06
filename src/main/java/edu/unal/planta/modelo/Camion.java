package edu.unal.planta.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * El camión de una fábrica (Entrega 3, sección 18): lleva las piezas de la bodega a la ensambladora
 * por el mapa de la ciudad y vuelve.
 *
 * <p><strong>Cómo elige el camino.</strong> Cada vez que llega a una intersección, corre
 * <strong>Dijkstra</strong> desde ahí hasta su destino con los costos de ese momento, y entra en la
 * primera calle del camino. Como los eventos de tráfico cambian los costos, una ruta calculada al
 * salir puede dejar de ser la mejor: por eso se recalcula en cada nodo. Dentro de una calle no se
 * recalcula, porque no puede cambiar de camino hasta llegar al otro extremo. Al entrar a una calle
 * toma su costo de ese momento: un evento que aparece después no lo afecta.</p>
 *
 * <p>El camión solo se mueve; quién lo carga y lo descarga es la {@link Organizacion}.</p>
 */
public final class Camion {

    private EstadoCamion estado;
    private int umbral;
    private final List<TipoPieza> carga;
    private int nodoActual;
    private int destino;
    private int nodoSiguiente;
    private int calleActual;
    private int ticksRestantes;
    private List<Integer> ruta;
    private int piezasEntregadas;

    /** Crea el camión estacionado en su fábrica, vacío y con el umbral inicial. */
    Camion() {
        this.carga = new ArrayList<>();
        reiniciar();
    }

    /** Lo deja estacionado, vacío, con el umbral inicial y sin entregas. */
    void reiniciar() {
        estado = EstadoCamion.EN_FABRICA;
        umbral = ConfiguracionPlanta.UMBRAL_CAMION_INICIAL;
        carga.clear();
        nodoActual = -1;
        destino = -1;
        nodoSiguiente = -1;
        calleActual = -1;
        ticksRestantes = 0;
        ruta = List.of();
        piezasEntregadas = 0;
    }

    /**
     * Indica si debe salir: está en la fábrica, el umbral no es 0 y la bodega llegó al umbral.
     *
     * @param piezasEnBodega piezas que hay en la bodega
     * @return {@code true} si debe salir
     */
    boolean debeSalir(int piezasEnBodega) {
        return estado == EstadoCamion.EN_FABRICA && umbral > 0 && piezasEnBodega >= umbral;
    }

    /**
     * Sale cargado desde su fábrica hacia la ensambladora. Todavía no entra a ninguna calle: eso lo
     * hace {@link #mover(Mapa)}.
     *
     * @param piezas      las piezas que lleva
     * @param nodoFabrica intersección de su fábrica
     * @param nodoDestino intersección de la ensambladora
     */
    void salir(List<TipoPieza> piezas, int nodoFabrica, int nodoDestino) {
        carga.addAll(piezas);
        estado = EstadoCamion.DE_IDA;
        nodoActual = nodoFabrica;
        destino = nodoDestino;
    }

    /**
     * Avanza un tick. En una calle, resta un tick; al terminarla queda en la intersección del otro
     * extremo. En una intersección que no es su destino, corre Dijkstra y entra en la primera calle del
     * camino, con el costo que tiene en ese momento.
     *
     * <p>Complejidad: O(1) dentro de una calle; O((V + E) log V) al llegar a una intersección.</p>
     *
     * @param mapa el mapa de la ciudad
     * @return {@code true} si en este tick llegó a su destino
     */
    boolean mover(Mapa mapa) {
        if (estado == EstadoCamion.EN_FABRICA) {
            return false;
        }
        if (calleActual >= 0) {
            ticksRestantes--;
            if (ticksRestantes > 0) {
                return false;
            }
            nodoActual = nodoSiguiente;
            nodoSiguiente = -1;
            calleActual = -1;
        }
        if (nodoActual == destino) {
            ruta = List.of();
            return true;
        }
        ruta = mapa.caminoMasCorto(nodoActual, destino);
        nodoSiguiente = ruta.get(1);
        calleActual = mapa.calleEntre(nodoActual, nodoSiguiente);
        ticksRestantes = mapa.costo(calleActual);
        return false;
    }

    /**
     * Entrega su carga en la ensambladora y emprende el regreso a su fábrica.
     *
     * @param nodoFabrica intersección de su fábrica
     * @return las piezas que llevaba
     */
    List<TipoPieza> descargar(int nodoFabrica) {
        List<TipoPieza> entregadas = List.copyOf(carga);
        piezasEntregadas += entregadas.size();
        carga.clear();
        estado = EstadoCamion.DE_REGRESO;
        destino = nodoFabrica;
        return entregadas;
    }

    /** Queda estacionado en su fábrica. */
    void estacionar() {
        estado = EstadoCamion.EN_FABRICA;
        nodoActual = -1;
        destino = -1;
    }

    /**
     * Cambia el umbral de envío.
     *
     * @param nuevo de 0 (no sale nunca) a {@link ConfiguracionPlanta#CAPACIDAD_CAMION}
     * @throws IllegalArgumentException si está fuera de rango
     */
    void cambiarUmbral(int nuevo) {
        if (nuevo < 0 || nuevo > ConfiguracionPlanta.CAPACIDAD_CAMION) {
            throw new IllegalArgumentException("El umbral debe estar entre 0 y "
                    + ConfiguracionPlanta.CAPACIDAD_CAMION + ": " + nuevo);
        }
        umbral = nuevo;
    }

    /** @return dónde está */
    public EstadoCamion estado() {
        return estado;
    }

    /** @return piezas que hacen salir al camión; 0 si no sale nunca */
    public int umbral() {
        return umbral;
    }

    /** @return las piezas que lleva, no modificable */
    public List<TipoPieza> carga() {
        return List.copyOf(carga);
    }

    /** @return intersección donde está, o de la que salió si va por una calle; -1 si está en la fábrica */
    public int nodoActual() {
        return nodoActual;
    }

    /** @return intersección a la que va por la calle actual, o -1 si no está en una calle */
    public int nodoSiguiente() {
        return nodoSiguiente;
    }

    /** @return la calle por la que va, o -1 si no está en una calle */
    public int calleActual() {
        return calleActual;
    }

    /** @return ticks que le faltan para salir de la calle actual */
    public int ticksRestantes() {
        return ticksRestantes;
    }

    /** @return intersección a la que va, o -1 si está en la fábrica */
    public int destino() {
        return destino;
    }

    /** @return el último camino que calculó Dijkstra, de su nodo al destino; vacío si no ha calculado */
    public List<Integer> ruta() {
        return ruta;
    }

    /** @return cuántas piezas ha entregado en la partida */
    public int piezasEntregadas() {
        return piezasEntregadas;
    }
}
