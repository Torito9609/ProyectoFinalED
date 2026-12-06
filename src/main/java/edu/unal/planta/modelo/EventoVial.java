package edu.unal.planta.modelo;

/**
 * Evento de tráfico en una calle del mapa: le suma un costo extra durante unos ticks.
 *
 * <p>Solo guarda los datos y cuenta los ticks que le quedan. Quien cambia el peso de la calle en
 * el grafo es el {@link Mapa}, al crear el evento y al vencer.</p>
 */
public final class EventoVial {

    private final int idCalle;
    private final int extra;
    private int ticksRestantes;

    /**
     * Crea un evento.
     *
     * @param idCalle  calle afectada
     * @param extra    costo que se suma al de la calle, entre 1 y 10
     * @param duracion ticks que dura, entre 1 y 10
     */
    EventoVial(int idCalle, int extra, int duracion) {
        this.idCalle = idCalle;
        this.extra = extra;
        this.ticksRestantes = duracion;
    }

    /** Resta un tick. Complejidad: O(1). */
    void avanzar() {
        ticksRestantes--;
    }

    /**
     * Indica si el evento ya venció.
     *
     * @return {@code true} si no le quedan ticks
     */
    public boolean vencido() {
        return ticksRestantes <= 0;
    }

    /** @return id de la calle afectada */
    public int idCalle() {
        return idCalle;
    }

    /** @return costo extra que suma a la calle */
    public int extra() {
        return extra;
    }

    /** @return ticks que le quedan */
    public int ticksRestantes() {
        return ticksRestantes;
    }
}
