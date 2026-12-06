import edu.unal.planta.modelo.*;
import edu.unal.planta.modelo.comandos.CambiarPiezaSeleccionada;
import java.util.*;

/**
 * Calibración de la Entrega 3 (commit E3-15): juega partidas completas con estrategias fijas y mide
 * el resultado. No es parte de la aplicación: es la herramienta con que se eligieron los precios.
 *
 * <p>Uso, desde la raíz del backend: {@code ./mvnw -q compile} y luego
 * {@code java -cp target/classes herramientas/Calibracion.java [umbral]}. El umbral es el del camión
 * (por defecto 10).</p>
 *
 * <p>Estrategias: "Nada" no fabrica; las demás eligen un producto y fabrican siempre la pieza de su
 * receta de la que menos tienen (en bodega, en proceso, en el camión y en la ensambladora), y
 * reponen cada material cuando baja de 10. El mantenimiento va en automático.</p>
 */
public class Calibracion {

    static final int SEMILLAS = 5;
    static final int TICKS = ConfiguracionPlanta.DURACION_PARTIDA;
    static final int REPONER_DEBAJO_DE = 10;

    record Estrategia(String nombre, TipoProducto producto) {}

    public static void main(String[] args) {
        int umbral = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        List<Estrategia> estrategias = List.of(
                new Estrategia("Nada", null),
                new Estrategia("Tornillos", TipoProducto.TORNILLOS_AL_DETAL),
                new Estrategia("Ventiladores", TipoProducto.VENTILADOR),
                new Estrategia("Motores", TipoProducto.MOTOR));
        System.out.printf("Presupuesto %,d · umbral camión %d · %d semillas × 3 compañías × %d ticks%n",
                ConfiguracionPlanta.PRESUPUESTO_INICIAL, umbral, SEMILLAS, TICKS);
        System.out.printf("%-13s %12s %12s %12s %9s %8s %8s %10s%n", "Estrategia", "Caja final",
                "Ingresos", "Costos", "Vendidos", "Fallos", "Quiebra", "Material");
        for (Estrategia e : estrategias) {
            jugar(e, umbral);
        }
    }

    static void jugar(Estrategia e, int umbral) {
        long caja = 0, ingresos = 0, costos = 0, vendidos = 0, fallos = 0, quiebras = 0, material = 0;
        int n = 0;
        for (long semilla = 1; semilla <= SEMILLAS; semilla++) {
            Organizacion org = new Organizacion(semilla);
            for (int id = 0; id < org.companias().size(); id++) {
                Planta p = org.companias().get(id);
                p.cambiarUmbralCamion(e.producto == null ? 0 : umbral);
                if (e.producto != null) org.cambiarProducto(id, e.producto);
            }
            long[] gastoMaterial = new long[org.companias().size()];
            for (int t = 0; t < TICKS; t++) {
                for (int id = 0; id < org.companias().size(); id++) {
                    Planta p = org.companias().get(id);
                    if (e.producto == null || p.enQuiebra()) continue;
                    elegirPieza(org, id, p, e.producto);
                    gastoMaterial[id] += reponer(p);
                }
                org.tick();
            }
            for (int id = 0; id < org.companias().size(); id++) {
                Planta p = org.companias().get(id);
                caja += p.caja(); ingresos += p.ingresos(); costos += p.costos();
                fallos += p.numeroFallos(); quiebras += p.enQuiebra() ? 1 : 0;
                vendidos += org.ensambladora().linea(id).vendidos().values().stream().mapToInt(Integer::intValue).sum();
                material += gastoMaterial[id];
                n++;
            }
        }
        System.out.printf("%-13s %,12d %,12d %,12d %9.1f %8.1f %5d/%d %,10d%n", e.nombre, caja / n,
                ingresos / n, costos / n, (double) vendidos / n, (double) fallos / n, quiebras, n, material / n);
    }

    /** Fabrica la pieza de la receta de la que menos hay (bodega + en proceso + camión + línea). */
    static void elegirPieza(Organizacion org, int id, Planta p, TipoProducto producto) {
        Map<TipoPieza, Integer> cuenta = new EnumMap<>(TipoPieza.class);
        for (TipoPieza pieza : producto.piezas().keySet()) cuenta.put(pieza, 0);
        for (TipoPieza pieza : p.bodega()) cuenta.computeIfPresent(pieza, (k, v) -> v + 1);
        for (PiezaEnProceso pieza : p.piezasEnProceso()) cuenta.computeIfPresent(pieza.tipo(), (k, v) -> v + 1);
        for (TipoPieza pieza : p.camion().carga()) cuenta.computeIfPresent(pieza, (k, v) -> v + 1);
        org.ensambladora().linea(id).inventario().forEach((k, v) -> cuenta.computeIfPresent(k, (kk, vv) -> vv + v));
        TipoPieza menor = null;
        for (Map.Entry<TipoPieza, Integer> c : cuenta.entrySet()) {
            int porProducto = c.getValue() / producto.piezas().get(c.getKey());
            if (menor == null || porProducto < cuenta.get(menor) / producto.piezas().get(menor)) menor = c.getKey();
        }
        if (menor != p.piezaSeleccionada()) p.ejecutar(new CambiarPiezaSeleccionada(p, menor));
    }

    /** Si un material baja de 10, lo llena hasta el tope si alcanza la caja. Devuelve lo gastado. */
    static long reponer(Planta p) {
        long gastado = 0;
        for (Material m : Material.values()) {
            int faltan = ConfiguracionPlanta.TOPE_MATERIAL - p.existencias(m);
            if (p.existencias(m) < REPONER_DEBAJO_DE && m.precio() * faltan < p.caja()) {
                p.comprarMaterial(m, faltan);
                gastado += m.precio() * faltan;
            }
        }
        return gastado;
    }
}
