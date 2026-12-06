package edu.unal.planta.api.dto;

/**
 * Cuerpo de {@code PUT /api/companias/{id}/ensamble/producto}.
 *
 * @param producto código del producto, por ejemplo {@code MOTOR}, o {@code null} para ninguno
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record ProductoSeleccionDto(String producto) {
}
