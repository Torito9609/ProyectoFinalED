package edu.unal.planta.api.dto;

/**
 * Una calle del mapa: una arista del grafo, con lo que cuesta recorrerla ahora.
 *
 * @param id             id de la calle
 * @param nodoA          un extremo
 * @param nodoB          el otro extremo
 * @param costo          ticks que tarda un camión en recorrerla ahora (2 sin evento)
 * @param extraEvento    costo que suma su evento de tráfico; 0 si no tiene
 * @param ticksEvento    ticks que le quedan al evento; 0 si no tiene
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record CalleDto(int id, int nodoA, int nodoB, int costo, int extraEvento, int ticksEvento) {
}
