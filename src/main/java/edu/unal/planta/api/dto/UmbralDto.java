package edu.unal.planta.api.dto;

/**
 * Cuerpo de {@code PUT /api/companias/{id}/camion/umbral}.
 *
 * @param umbral piezas en la bodega que hacen salir al camión, de 0 (no sale nunca) a 10
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record UmbralDto(Integer umbral) {
}
