package edu.unal.planta.modelo;

/**
 * Un paso de la ruta de una pieza: en qué tipo de máquina se hace, con qué carga trabaja la máquina
 * y cuántos ticks tarda.
 *
 * @param tipoMaquina tipo de máquina que hace esta etapa
 * @param carga       carga de la máquina durante la etapa, de 0 a 100
 * @param ticks       ticks que tarda la etapa con la máquina operando
 */
public record Etapa(TipoMaquina tipoMaquina, int carga, int ticks) {
}
