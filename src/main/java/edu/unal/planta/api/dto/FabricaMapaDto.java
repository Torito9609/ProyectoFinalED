package edu.unal.planta.api.dto;

/**
 * Dónde está la fábrica de una compañía en el mapa.
 *
 * @param idCompania id de la compañía
 * @param nombre     nombre de la compañía
 * @param nodo       intersección donde está
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record FabricaMapaDto(int idCompania, String nombre, int nodo) {
}
