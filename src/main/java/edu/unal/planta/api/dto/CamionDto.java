package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.Camion;
import java.util.List;

/**
 * El camión de una fábrica (Entrega 3).
 *
 * @param idCompania       id de su compañía
 * @param estado           {@code EN_FABRICA}, {@code DE_IDA} o {@code DE_REGRESO}
 * @param umbral           piezas en la bodega que lo hacen salir; 0 si no sale nunca
 * @param carga            piezas que lleva, en el orden en que salieron de la bodega
 * @param nodoActual       intersección donde está, o de la que salió si va por una calle; -1 en la fábrica
 * @param nodoSiguiente    intersección a la que va por la calle actual; -1 si no está en una calle
 * @param calleActual      calle por la que va; -1 si no está en una calle
 * @param ticksRestantes   ticks que le faltan para salir de la calle actual
 * @param destino          intersección a la que va; -1 en la fábrica
 * @param ruta             el último camino que calculó Dijkstra, de su nodo al destino
 * @param piezasEntregadas piezas que ha entregado en la partida
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record CamionDto(int idCompania, String estado, int umbral, List<String> carga, int nodoActual,
                        int nodoSiguiente, int calleActual, int ticksRestantes, int destino,
                        List<Integer> ruta, int piezasEntregadas) {

    /**
     * Copia un camión del modelo.
     *
     * @param idCompania id de su compañía
     * @param camion     el camión
     * @return la copia
     */
    public static CamionDto desde(int idCompania, Camion camion) {
        return new CamionDto(idCompania, camion.estado().name(), camion.umbral(),
                camion.carga().stream().map(Enum::name).toList(), camion.nodoActual(),
                camion.nodoSiguiente(), camion.calleActual(), camion.ticksRestantes(), camion.destino(),
                List.copyOf(camion.ruta()), camion.piezasEntregadas());
    }
}
