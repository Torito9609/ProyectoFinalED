package edu.unal.planta.estructuras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Grafo ponderado y no dirigido, guardado como <strong>lista de adyacencia</strong>, con el
 * camino más barato entre dos nodos calculado por <strong>Dijkstra</strong>.
 *
 * <p>En el proyecto, los nodos son las intersecciones de la ciudad y las aristas son las calles.
 * La clase no sabe nada de calles ni de camiones: solo de nodos numerados y aristas con peso.</p>
 *
 * <p><strong>Representación.</strong> Los nodos son los enteros {@code 0..n-1}. Para cada nodo
 * hay una lista con sus aristas ({@code ArrayList<ArrayList<Arista>>}). Cada arista guarda el nodo
 * del otro extremo y el <em>id</em> de la calle. El peso no va en la arista sino en un arreglo
 * dinámico indexado por el id de la calle: como la calle es no dirigida, aparece en la lista de
 * sus dos extremos, y así cambiar su peso es una sola escritura que ven los dos sentidos.</p>
 *
 * <p><strong>Por qué lista y no matriz de adyacencia.</strong> Una ciudad en cuadrícula es un
 * grafo disperso: cada nodo tiene a lo sumo 4 vecinos. Con la lista, recorrer los vecinos de un
 * nodo cuesta O(grado) y la memoria es O(V + E); con una matriz, recorrerlos costaría O(V) y la
 * memoria sería O(V²).</p>
 *
 * <p>Complejidades: agregar una calle, O(1) amortizado; leer o cambiar el peso de una calle, O(1);
 * camino más barato, O((V + E) log V).</p>
 */
public final class Grafo {

    /** Arista vista desde uno de sus extremos: a qué nodo lleva y qué calle es. */
    private record Arista(int destino, int idCalle) {
    }

    /** Nodo pendiente en la cola de Dijkstra, con la distancia con que se encoló. */
    private record Pendiente(int nodo, int distancia) {
    }

    /** Orden de la cola de Dijkstra: menor distancia primero; si empatan, menor id de nodo. */
    private static final Comparator<Pendiente> ORDEN_PENDIENTES =
            Comparator.comparingInt(Pendiente::distancia).thenComparingInt(Pendiente::nodo);

    /** Lista de adyacencia: en la posición {@code i}, las aristas que salen del nodo {@code i}. */
    private final List<List<Arista>> adyacencia;

    /** Peso de cada calle, indexado por su id. */
    private final List<Integer> pesos;

    /** Los dos extremos de cada calle, indexados por su id. */
    private final List<int[]> extremos;

    /**
     * Crea un grafo con {@code numeroNodos} nodos y ninguna calle.
     *
     * <p>Complejidad: O(V).</p>
     *
     * @param numeroNodos cantidad de nodos; debe ser al menos 1
     * @throws IllegalArgumentException si es menor que 1
     */
    public Grafo(int numeroNodos) {
        if (numeroNodos < 1) {
            throw new IllegalArgumentException(
                    "El grafo debe tener al menos un nodo, se recibió " + numeroNodos);
        }
        adyacencia = new ArrayList<>(numeroNodos);
        for (int i = 0; i < numeroNodos; i++) {
            adyacencia.add(new ArrayList<>());
        }
        pesos = new ArrayList<>();
        extremos = new ArrayList<>();
    }

    /**
     * Agrega una calle no dirigida entre dos nodos.
     *
     * <p>Complejidad: O(1) amortizado: se agrega una arista al final de la lista de cada extremo.</p>
     *
     * @param a    un extremo
     * @param b    el otro extremo
     * @param peso costo de recorrerla; no puede ser negativo, porque Dijkstra no lo admite
     * @return el id de la calle nueva: 0 la primera, 1 la segunda y así
     * @throws IndexOutOfBoundsException si algún nodo no existe
     * @throws IllegalArgumentException  si el peso es negativo
     */
    public int agregarCalle(int a, int b, int peso) {
        validarNodo(a);
        validarNodo(b);
        validarPeso(peso);
        int id = pesos.size();
        pesos.add(peso);
        extremos.add(new int[] {a, b});
        adyacencia.get(a).add(new Arista(b, id));
        adyacencia.get(b).add(new Arista(a, id));
        return id;
    }

    /**
     * Cambia el peso de una calle. Lo ven los dos sentidos.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @param idCalle id de la calle
     * @param peso    peso nuevo; no puede ser negativo
     * @throws IndexOutOfBoundsException si la calle no existe
     * @throws IllegalArgumentException  si el peso es negativo
     */
    public void cambiarPeso(int idCalle, int peso) {
        validarPeso(peso);
        pesos.set(idCalle, peso);
    }

    /**
     * Devuelve el peso de una calle.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @param idCalle id de la calle
     * @return su peso actual
     * @throws IndexOutOfBoundsException si la calle no existe
     */
    public int peso(int idCalle) {
        return pesos.get(idCalle);
    }

    /**
     * Devuelve un extremo de la calle: el primero que se dio al agregarla.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @param idCalle id de la calle
     * @return el nodo {@code a} de {@link #agregarCalle}
     */
    public int extremoA(int idCalle) {
        return extremos.get(idCalle)[0];
    }

    /**
     * Devuelve el otro extremo de la calle: el segundo que se dio al agregarla.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @param idCalle id de la calle
     * @return el nodo {@code b} de {@link #agregarCalle}
     */
    public int extremoB(int idCalle) {
        return extremos.get(idCalle)[1];
    }

    /**
     * Busca la calle que une dos nodos vecinos.
     *
     * <p>Complejidad: O(grado de {@code a}): se recorre la lista de adyacencia de {@code a}.</p>
     *
     * @param a un nodo
     * @param b el otro
     * @return el id de la calle, o -1 si no son vecinos
     * @throws IndexOutOfBoundsException si {@code a} no existe
     */
    public int calleEntre(int a, int b) {
        validarNodo(a);
        for (Arista arista : adyacencia.get(a)) {
            if (arista.destino() == b) {
                return arista.idCalle();
            }
        }
        return -1;
    }

    /**
     * Devuelve el número de nodos.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @return V
     */
    public int numeroNodos() {
        return adyacencia.size();
    }

    /**
     * Devuelve el número de calles.
     *
     * <p>Complejidad: O(1).</p>
     *
     * @return E
     */
    public int numeroCalles() {
        return pesos.size();
    }

    /**
     * Calcula el camino más barato entre dos nodos con el algoritmo de Dijkstra.
     *
     * <p><strong>Cómo funciona.</strong> {@code distancia[v]} es el costo más bajo conocido para
     * llegar a {@code v}, y {@code previo[v]} el nodo desde donde se llegó. Un montículo
     * ({@code PriorityQueue}) entrega siempre el nodo pendiente más cercano. Al sacarlo, su
     * distancia ya es definitiva (los pesos no son negativos), se cierra y se intenta mejorar la
     * distancia de cada vecino ("relajar"). El camino se arma al final siguiendo {@code previo}
     * hacia atrás desde el destino.</p>
     *
     * <p><strong>Descarte perezoso.</strong> {@code PriorityQueue} no permite bajar la clave de un
     * elemento que ya está adentro. Por eso, cuando se mejora la distancia de un nodo, se encola
     * otra vez con la distancia nueva, y la entrada vieja se queda. Cuando la vieja sale del
     * montículo, el nodo ya está cerrado y se ignora.</p>
     *
     * <p><strong>Empates.</strong> Si dos nodos pendientes tienen la misma distancia, sale primero
     * el de menor id, y un camino solo se reemplaza por otro estrictamente más barato. Así, con
     * los mismos pesos, el resultado siempre es el mismo camino.</p>
     *
     * <p>Complejidad: O((V + E) log V). Se detiene en cuanto el destino sale del montículo.</p>
     *
     * @param origen  nodo de partida
     * @param destino nodo de llegada
     * @return los nodos del camino, de {@code origen} a {@code destino}, ambos incluidos; solo
     *         {@code [origen]} si son el mismo; una lista vacía si el destino no se puede alcanzar
     * @throws IndexOutOfBoundsException si algún nodo no existe
     */
    public List<Integer> caminoMasCorto(int origen, int destino) {
        validarNodo(origen);
        validarNodo(destino);
        int n = numeroNodos();
        int[] distancia = new int[n];
        int[] previo = new int[n];
        boolean[] cerrado = new boolean[n];
        Arrays.fill(distancia, Integer.MAX_VALUE);
        Arrays.fill(previo, -1);

        PriorityQueue<Pendiente> pendientes = new PriorityQueue<>(ORDEN_PENDIENTES);
        distancia[origen] = 0;
        pendientes.add(new Pendiente(origen, 0));

        while (!pendientes.isEmpty()) {
            int actual = pendientes.poll().nodo();
            if (cerrado[actual]) {
                continue; // entrada vieja: descarte perezoso
            }
            cerrado[actual] = true;
            if (actual == destino) {
                break;
            }
            for (Arista arista : adyacencia.get(actual)) {
                int vecino = arista.destino();
                int nueva = distancia[actual] + pesos.get(arista.idCalle());
                if (!cerrado[vecino] && nueva < distancia[vecino]) {
                    distancia[vecino] = nueva;
                    previo[vecino] = actual;
                    pendientes.add(new Pendiente(vecino, nueva));
                }
            }
        }

        if (!cerrado[destino]) {
            return List.of();
        }
        List<Integer> camino = new ArrayList<>();
        for (int nodo = destino; nodo != -1; nodo = previo[nodo]) {
            camino.add(nodo);
        }
        Collections.reverse(camino);
        return camino;
    }

    private void validarNodo(int nodo) {
        if (nodo < 0 || nodo >= numeroNodos()) {
            throw new IndexOutOfBoundsException(
                    "El nodo " + nodo + " no existe; hay " + numeroNodos() + " nodos");
        }
    }

    private static void validarPeso(int peso) {
        if (peso < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo, se recibió " + peso);
        }
    }
}
