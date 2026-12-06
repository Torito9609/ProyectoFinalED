package edu.unal.planta.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * La línea de una compañía dentro de la ensambladora (Entrega 3, sección 18): guarda las piezas que
 * le traen sus camiones, arma el producto que eligió el jugador y lo vende.
 *
 * <p><strong>Estructuras.</strong> El inventario de piezas y la cuenta de productos vendidos son
 * {@code EnumMap}: arreglos indexados por el ordinal del enumerado, O(1) por consulta. El inventario
 * no tiene tope.</p>
 *
 * <p>Tiene una sola estación: arma un producto a la vez. Un producto de 0 ticks se vende en el mismo
 * tick en que empieza: así funciona la venta directa de una pieza.</p>
 */
public final class LineaEnsamble {

    private final Map<TipoPieza, Integer> inventario;
    private final Map<TipoProducto, Integer> vendidos;
    private TipoProducto productoSeleccionado;
    private TipoProducto enCurso;
    private int ticksRestantes;

    /** Crea la línea vacía, sin producto seleccionado. */
    LineaEnsamble() {
        this.inventario = new EnumMap<>(TipoPieza.class);
        this.vendidos = new EnumMap<>(TipoProducto.class);
        reiniciar();
    }

    /** La deja vacía, sin producto seleccionado ni en curso, y sin ventas. */
    void reiniciar() {
        for (TipoPieza pieza : TipoPieza.values()) {
            inventario.put(pieza, 0);
        }
        for (TipoProducto producto : TipoProducto.values()) {
            vendidos.put(producto, 0);
        }
        productoSeleccionado = null;
        enCurso = null;
        ticksRestantes = 0;
    }

    /**
     * Guarda las piezas que trae un camión.
     *
     * <p>Complejidad: O(k), con k las piezas.</p>
     *
     * @param piezas piezas recibidas
     */
    void recibir(List<TipoPieza> piezas) {
        for (TipoPieza pieza : piezas) {
            inventario.merge(pieza, 1, Integer::sum);
        }
    }

    /**
     * Cambia el producto que arma. El que está en curso termina igual.
     *
     * @param producto producto nuevo, o {@code null} para no armar ninguno
     */
    void cambiarProducto(TipoProducto producto) {
        productoSeleccionado = producto;
    }

    /**
     * Avanza un tick: el producto en curso resta un tick y, al terminar, se vende. Si la estación queda
     * libre, hay producto seleccionado y están sus piezas, las descuenta y empieza otro; si es de 0
     * ticks, se vende de inmediato.
     *
     * <p>Complejidad: O(p), con p los tipos de pieza de la receta.</p>
     *
     * @return los productos vendidos en este tick (a lo sumo dos: el que terminó y uno de 0 ticks)
     */
    List<TipoProducto> tick() {
        List<TipoProducto> vendidosAhora = new ArrayList<>();
        if (enCurso != null) {
            ticksRestantes--;
            if (ticksRestantes <= 0) {
                vender(vendidosAhora);
            }
        }
        if (enCurso == null && productoSeleccionado != null && hayPiezasPara(productoSeleccionado)) {
            for (Map.Entry<TipoPieza, Integer> gasto : productoSeleccionado.piezas().entrySet()) {
                inventario.merge(gasto.getKey(), -gasto.getValue(), Integer::sum);
            }
            enCurso = productoSeleccionado;
            ticksRestantes = enCurso.ticks();
            if (ticksRestantes == 0) {
                vender(vendidosAhora);
            }
        }
        return vendidosAhora;
    }

    private void vender(List<TipoProducto> vendidosAhora) {
        vendidos.merge(enCurso, 1, Integer::sum);
        vendidosAhora.add(enCurso);
        enCurso = null;
    }

    private boolean hayPiezasPara(TipoProducto producto) {
        for (Map.Entry<TipoPieza, Integer> gasto : producto.piezas().entrySet()) {
            if (inventario.get(gasto.getKey()) < gasto.getValue()) {
                return false;
            }
        }
        return true;
    }

    /** @return piezas de cada tipo en el inventario, no modificable */
    public Map<TipoPieza, Integer> inventario() {
        return Collections.unmodifiableMap(inventario);
    }

    /** @return productos vendidos de cada tipo en la partida, no modificable */
    public Map<TipoProducto, Integer> vendidos() {
        return Collections.unmodifiableMap(vendidos);
    }

    /** @return el producto que arma, o {@code null} si ninguno */
    public TipoProducto productoSeleccionado() {
        return productoSeleccionado;
    }

    /** @return el producto que está armando, o {@code null} si la estación está libre */
    public TipoProducto enCurso() {
        return enCurso;
    }

    /** @return ticks que le faltan al producto en curso */
    public int ticksRestantes() {
        return enCurso == null ? 0 : ticksRestantes;
    }
}
