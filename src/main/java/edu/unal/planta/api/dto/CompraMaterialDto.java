package edu.unal.planta.api.dto;

/**
 * Cuerpo de {@code POST /api/companias/{id}/materiales}.
 *
 * @param material código del material, por ejemplo {@code METAL}
 * @param cantidad unidades a comprar
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record CompraMaterialDto(String material, Integer cantidad) {
}
