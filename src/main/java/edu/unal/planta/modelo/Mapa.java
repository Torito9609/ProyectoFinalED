package edu.unal.planta.modelo;

import edu.unal.planta.estructuras.Grafo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Mapa de la ciudad: una cuadrícula de intersecciones unidas por calles, con eventos de tráfico
 * que encarecen algunas calles por un tiempo (sección 18 de {@code CLAUDE.md}).
 *
 * <p><strong>Estructura.</strong> Las calles viven en un {@link Grafo}: cada intersección es un
 * nodo y cada calle una arista con peso, que es lo que tarda un camión en recorrerla. El nodo de
 * la fila {@code f} y la columna {@code c} es {@code f × lado + c}. Los eventos activos van en un
 * {@code ArrayList} que se recorre en cada tick, y un arreglo de {@code boolean} indexado por calle
 * dice en O(1) si una calle ya tiene evento.</p>
 *
 * <p><strong>Ubicaciones.</strong> La ensambladora está en el nodo central. Las fábricas ocupan
 * los nodos del borde, primero las cuatro esquinas: la compañía {@code i} está en la posición
 * {@code i} de esa lista. Por eso caben a lo sumo {@link #maximoFabricas()} fábricas.</p>
 *
 * <p>El mapa tiene su propio {@code Random}: con la misma semilla aparecen los mismos eventos.</p>
 */
public final class Mapa {

    private final int lado;
    private final Grafo grafo;
    private final Random random;

    /** Eventos activos, en el orden en que aparecieron. */
    private final List<EventoVial> eventos;

    /** En la posición {@code i}, si la calle {@code i} tiene un evento activo. */
    private final boolean[] conEvento;

    /** Nodo de cada fábrica: en la posición {@code i}, el de la compañía {@code i}. */
    private final List<Integer> nodosFabrica;

    /**
     * Crea el mapa sin eventos: todas las calles cuestan {@link ConfiguracionPlanta#COSTO_CALLE}.
     *
     * <p>Complejidad: O(V + E).</p>
     *
     * @param semilla semilla de los eventos de tráfico
     */
    public Mapa(long semilla) {
        this.lado = ConfiguracionPlanta.LADO_MAPA;
        this.grafo = new Grafo(lado * lado);
        this.random = new Random(semilla);
        this.eventos = new ArrayList<>();
        for (int f = 0; f < lado; f++) {
            for (int c = 0; c < lado; c++) {
                if (c + 1 < lado) {
                    grafo.agregarCalle(nodo(f, c), nodo(f, c + 1), ConfiguracionPlanta.COSTO_CALLE);
                }
                if (f + 1 < lado) {
                    grafo.agregarCalle(nodo(f, c), nodo(f + 1, c), ConfiguracionPlanta.COSTO_CALLE);
                }
            }
        }
        this.conEvento = new boolean[grafo.numeroCalles()];
        this.nodosFabrica = calcularNodosFabrica();
    }

    /**
     * Los nodos del borde, en el orden en que se reparten a las fábricas: las cuatro esquinas y
     * después el resto del borde, fila por fila.
     */
    private List<Integer> calcularNodosFabrica() {
        int ultimo = lado - 1;
        List<Integer> nodos = new ArrayList<>(List.of(
                nodo(0, 0), nodo(0, ultimo), nodo(ultimo, 0), nodo(ultimo, ultimo)));
        for (int f = 0; f < lado; f++) {
            for (int c = 0; c < lado; c++) {
                boolean borde = f == 0 || c == 0 || f == ultimo || c == ultimo;
                if (borde && !nodos.contains(nodo(f, c))) {
                    nodos.add(nodo(f, c));
                }
            }
        }
        return Collections.unmodifiableList(nodos);
    }

    private int nodo(int fila, int columna) {
        return fila * lado + columna;
    }

    /**
     * Avanza un tick: los eventos que vencen devuelven su calle al costo normal, y con
     * probabilidad {@link ConfiguracionPlanta#PROBABILIDAD_EVENTO} aparece uno nuevo en una calle
     * al azar que no tenga evento.
     *
     * <p>Complejidad: O(e + E), con e los eventos activos: se recorren los eventos, y para elegir
     * la calle del evento nuevo se juntan las calles libres.</p>
     */
    public void tick() {
        Iterator<EventoVial> iterador = eventos.iterator();
        while (iterador.hasNext()) {
            EventoVial evento = iterador.next();
            evento.avanzar();
            if (evento.vencido()) {
                grafo.cambiarPeso(evento.idCalle(), ConfiguracionPlanta.COSTO_CALLE);
                conEvento[evento.idCalle()] = false;
                iterador.remove();
            }
        }
        if (random.nextDouble() >= ConfiguracionPlanta.PROBABILIDAD_EVENTO) {
            return;
        }
        List<Integer> libres = new ArrayList<>();
        for (int calle = 0; calle < conEvento.length; calle++) {
            if (!conEvento[calle]) {
                libres.add(calle);
            }
        }
        if (libres.isEmpty()) {
            return;
        }
        int calle = libres.get(random.nextInt(libres.size()));
        int extra = 1 + random.nextInt(ConfiguracionPlanta.EXTRA_MAXIMO_EVENTO);
        int duracion = 1 + random.nextInt(ConfiguracionPlanta.DURACION_MAXIMA_EVENTO);
        eventos.add(new EventoVial(calle, extra, duracion));
        conEvento[calle] = true;
        grafo.cambiarPeso(calle, ConfiguracionPlanta.COSTO_CALLE + extra);
    }

    /**
     * Calcula el camino más barato con los costos de este momento (Dijkstra).
     *
     * <p>Complejidad: O((V + E) log V).</p>
     *
     * @param origen  nodo de partida
     * @param destino nodo de llegada
     * @return los nodos del camino, de origen a destino
     */
    public List<Integer> caminoMasCorto(int origen, int destino) {
        return grafo.caminoMasCorto(origen, destino);
    }

    /**
     * @param a un nodo
     * @param b un vecino suyo
     * @return el id de la calle que los une, o -1 si no son vecinos
     */
    public int calleEntre(int a, int b) {
        return grafo.calleEntre(a, b);
    }

    /** @return intersecciones por lado */
    public int lado() {
        return lado;
    }

    /** @return número de intersecciones */
    public int numeroNodos() {
        return grafo.numeroNodos();
    }

    /** @return número de calles */
    public int numeroCalles() {
        return grafo.numeroCalles();
    }

    /**
     * @param idCalle id de la calle
     * @return lo que cuesta recorrerla ahora, en ticks
     */
    public int costo(int idCalle) {
        return grafo.peso(idCalle);
    }

    /**
     * @param idCalle id de la calle
     * @return uno de sus extremos
     */
    public int extremoA(int idCalle) {
        return grafo.extremoA(idCalle);
    }

    /**
     * @param idCalle id de la calle
     * @return el otro extremo
     */
    public int extremoB(int idCalle) {
        return grafo.extremoB(idCalle);
    }

    /**
     * Devuelve los eventos activos. Complejidad: O(1), es una vista no modificable.
     *
     * @return eventos activos, del más antiguo al más reciente
     */
    public List<EventoVial> eventos() {
        return Collections.unmodifiableList(eventos);
    }

    /** @return el nodo central, donde está la ensambladora */
    public int nodoEnsambladora() {
        return nodo(lado / 2, lado / 2);
    }

    /**
     * @param idCompania id de la compañía
     * @return el nodo donde está su fábrica
     * @throws IndexOutOfBoundsException si el id pasa del máximo de fábricas
     */
    public int nodoFabrica(int idCompania) {
        return nodosFabrica.get(idCompania);
    }

    /** @return cuántas fábricas caben en el mapa: los nodos del borde */
    public int maximoFabricas() {
        return nodosFabrica.size();
    }
}
