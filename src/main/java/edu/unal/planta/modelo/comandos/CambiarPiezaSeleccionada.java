package edu.unal.planta.modelo.comandos;

import edu.unal.planta.modelo.Maquina;
import edu.unal.planta.modelo.Planta;
import edu.unal.planta.modelo.TipoPieza;
import java.util.Objects;

/**
 * Cambia la pieza que fabrica una fábrica (Entrega 3).
 *
 * <p>La pieza seleccionada decide qué piezas nuevas entran a la línea; las que ya están adentro
 * terminan su recorrido. "Ninguna" ({@code null}) deja de lanzar piezas.</p>
 *
 * <p>Se puede deshacer, con el mismo caso borde de los demás comandos: solo si la selección sigue
 * siendo la que dejó este comando.</p>
 */
public final class CambiarPiezaSeleccionada implements ComandoOperador {

    private final Planta planta;
    private final TipoPieza anterior;
    private final TipoPieza nueva;

    /**
     * Prepara el cambio de pieza.
     *
     * @param planta fábrica afectada
     * @param nueva  pieza nueva, o {@code null} para "ninguna"
     * @throws NullPointerException si la planta es nula
     */
    public CambiarPiezaSeleccionada(Planta planta, TipoPieza nueva) {
        this.planta = Objects.requireNonNull(planta, "La planta no puede ser nula");
        this.anterior = planta.piezaSeleccionada();
        this.nueva = nueva;
    }

    @Override
    public void ejecutar() {
        planta.cambiarPiezaSeleccionada(nueva);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Solo si la pieza seleccionada sigue siendo la que dejó este comando.</p>
     */
    @Override
    public boolean sePuedeDeshacer() {
        return planta.piezaSeleccionada() == nueva;
    }

    @Override
    public void deshacer() {
        if (!sePuedeDeshacer()) {
            throw new IllegalStateException("La pieza seleccionada ya cambió; no se puede deshacer");
        }
        planta.cambiarPiezaSeleccionada(anterior);
    }

    @Override
    public String descripcion() {
        return "Pieza: " + nombre(anterior) + " → " + nombre(nueva);
    }

    /**
     * {@inheritDoc}
     *
     * @return siempre {@code null}: el comando actúa sobre la fábrica, no sobre una máquina
     */
    @Override
    public Maquina maquina() {
        return null;
    }

    private static String nombre(TipoPieza pieza) {
        return pieza == null ? "ninguna" : pieza.descripcion();
    }
}
