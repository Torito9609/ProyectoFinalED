package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.PiezaEnProceso;

/**
 * Una pieza dentro de la fábrica.
 *
 * @param id               número de la pieza en su fábrica
 * @param tipo             código de la pieza, por ejemplo {@code EJE}
 * @param indiceMaquina    índice de la máquina donde está
 * @param ticksRestantes   ticks que le quedan a su etapa; 0 si terminó y espera la máquina siguiente
 * @param etapasPendientes cuántas etapas le faltan después de la actual
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record PiezaEnProcesoDto(int id, String tipo, int indiceMaquina, int ticksRestantes,
                                int etapasPendientes) {

    /**
     * Copia una pieza del modelo.
     *
     * @param pieza la pieza
     * @return la copia
     */
    public static PiezaEnProcesoDto desde(PiezaEnProceso pieza) {
        return new PiezaEnProcesoDto(pieza.id(), pieza.tipo().name(), pieza.indiceMaquina(),
                pieza.ticksRestantes(), pieza.etapasPendientes());
    }
}
