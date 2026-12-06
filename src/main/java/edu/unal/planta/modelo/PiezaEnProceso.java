package edu.unal.planta.modelo;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Una pieza que está recorriendo las máquinas de su ruta (Entrega 3, sección 18).
 *
 * <p><strong>Estructura.</strong> Las etapas que le faltan van en una <strong>cola FIFO</strong>
 * ({@code ArrayDeque}): la pieza visita sus máquinas en orden y nunca vuelve atrás. Pasar a la
 * siguiente etapa es {@code poll()}, O(1). Con un {@code ArrayList} y {@code remove(0)} costaría
 * O(n), porque se corren los elementos que quedan.</p>
 *
 * <p>La pieza solo cuenta ticks; quién la mueve de una máquina a otra es la {@link Planta}.</p>
 */
public final class PiezaEnProceso {

    private final int id;
    private final TipoPieza tipo;
    private final Queue<Etapa> etapasPendientes;
    private Etapa etapaActual;
    private int indiceMaquina;
    private int ticksRestantes;

    /**
     * Crea la pieza con toda su ruta pendiente. Todavía no está en ninguna máquina.
     *
     * @param id   número de la pieza en su fábrica
     * @param tipo qué pieza es
     */
    PiezaEnProceso(int id, TipoPieza tipo) {
        this.id = id;
        this.tipo = tipo;
        this.etapasPendientes = new ArrayDeque<>(tipo.ruta());
        this.indiceMaquina = -1;
    }

    /**
     * Mira la etapa siguiente sin sacarla.
     *
     * @return la siguiente etapa, o {@code null} si ya no le quedan
     */
    Etapa siguienteEtapa() {
        return etapasPendientes.peek();
    }

    /**
     * Entra a la máquina de su siguiente etapa: saca la etapa de la cola y empieza a contar sus ticks.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @param indice índice de la máquina en el inventario
     * @return la etapa que empieza, para que la máquina tome su carga
     */
    Etapa entrar(int indice) {
        etapaActual = etapasPendientes.poll();
        indiceMaquina = indice;
        ticksRestantes = etapaActual.ticks();
        return etapaActual;
    }

    /** Resta un tick de la etapa actual. */
    void avanzar() {
        ticksRestantes--;
    }

    /** @return {@code true} si terminó la etapa actual */
    boolean etapaTerminada() {
        return ticksRestantes <= 0;
    }

    /** @return {@code true} si ya no le quedan etapas por empezar */
    boolean rutaTerminada() {
        return etapasPendientes.isEmpty();
    }

    /** @return número de la pieza en su fábrica */
    public int id() {
        return id;
    }

    /** @return qué pieza es */
    public TipoPieza tipo() {
        return tipo;
    }

    /** @return la etapa que está haciendo */
    public Etapa etapaActual() {
        return etapaActual;
    }

    /** @return índice de la máquina donde está */
    public int indiceMaquina() {
        return indiceMaquina;
    }

    /** @return ticks que le quedan a la etapa actual; 0 si terminó y espera la máquina siguiente */
    public int ticksRestantes() {
        return Math.max(0, ticksRestantes);
    }

    /** @return cuántas etapas le faltan después de la actual */
    public int etapasPendientes() {
        return etapasPendientes.size();
    }
}
