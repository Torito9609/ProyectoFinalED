package edu.unal.planta.api.dto;

/**
 * Cuerpo de {@code PUT /api/companias/{id}/pieza}.
 *
 * @param tipo código de la pieza, por ejemplo {@code EJE}, o {@code null} para no fabricar ninguna
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record PiezaSeleccionDto(String tipo) {
}
