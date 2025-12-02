import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NodoUtils {

    public static NodoLigero agregarActivo(NodoLigero nodo, int indiceActivo, int k, Activo activo, double montoMaximoPerfil) {//crea nodo hijo 

        int[] nuevasCant = nodo.getCantidades().clone();
        nuevasCant[indiceActivo] += k; //se suman k unidades de ese activo

        double costoTotal = activo.getMontoMinimo() * k; 
        double proporcionInvertida = costoTotal / montoMaximoPerfil;
        double incrementoRetorno = activo.getRetorno() * proporcionInvertida;

        return new NodoLigero( //como crece el arbol (nivel +1, nuevas cantidades, mismo perfil, etc)
                nodo.getNivel() + 1,
                nuevasCant,
                nodo.getMontoAcumulado() + costoTotal,
                nodo.getValorRetorno() + incrementoRetorno,
                nodo.getPerfil()
        );
    }

    //vector de montos
    public static double[] calcularMontos(NodoLigero nodo, Activo[] activos) {
        double[] montos = new double[activos.length];
        int[] cant = nodo.getCantidades();
        for (int i = 0; i < activos.length; i++) {
            if (cant[i] > 0) {
                montos[i] = cant[i] * activos[i].getMontoMinimo();
            }
        }
        return montos;
    }

    //activos seleccionados
    public static List<Activo> obtenerActivosSeleccionados(NodoLigero nodo, Activo[] activos) {
        List<Activo> lista = new ArrayList<>();
        int[] cant = nodo.getCantidades();
        for (int i = 0; i < cant.length; i++) {
            for (int j = 0; j < cant[i]; j++) {
                lista.add(activos[i]);
            }
        }
        return lista;
    }

    // activos distintos
    public static int contarActivosDistintos(NodoLigero nodo) {
        int count = 0;
        for (int c : nodo.getCantidades()) {
            if (c > 0) count++;
        }
        return count;
    }

    // inversión por tipo/sector
    //inversión acumulada por tipo de activo.
    public static Map<String, Double> inversionPorTipo(NodoLigero nodo, Activo[] activos) {
        Map<String, Double> map = new HashMap<>();
        int[] cant = nodo.getCantidades();
        for (int i = 0; i < cant.length; i++) {
            if (cant[i] > 0) {
                String tipo = activos[i].getTipo();
                double monto = cant[i] * activos[i].getMontoMinimo();
                map.merge(tipo, monto, Double::sum);
            }
        }
        return map;
    }

    //inversión acumulada por sector.
    public static Map<String, Double> inversionPorSector(NodoLigero nodo, Activo[] activos) {
        Map<String, Double> map = new HashMap<>();
        int[] cant = nodo.getCantidades();
        for (int i = 0; i < cant.length; i++) {
            if (cant[i] > 0) {
                String sector = activos[i].getSector();
                double monto = cant[i] * activos[i].getMontoMinimo();
                map.merge(sector, monto, Double::sum);
            }
        }
        return map;
    }

}