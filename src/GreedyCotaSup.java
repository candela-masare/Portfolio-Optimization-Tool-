import java.util.ArrayList;
import java.util.List;

public class GreedyCotaSup {
    public static double calcular(NodoLigero nodo, int idxInicio, Activo[] activos, double presupuesto, double montoMaximoPerfil) {

        double presupuestoDisponible = presupuesto - nodo.getMontoAcumulado();
        if (presupuestoDisponible <= 0)
            return nodo.getValorRetorno();

        double retornoAcumulado = nodo.getValorRetorno();

        List<Activo> activosOrdenados = ordenarPorEficiencia(idxInicio, activos);

        if (montoMaximoPerfil <= 0)
            montoMaximoPerfil = presupuesto;

        for (Activo activo : activosOrdenados) {

            if (presupuestoDisponible <= 0.0001)
                break;

            double costoMinimo = activo.getMontoMinimo();
            double tasaRetorno = activo.getRetorno();
            if (costoMinimo <= 0)
                continue;

            if (presupuestoDisponible >= costoMinimo) {
                long unidadesEnteras = (long) (presupuestoDisponible / costoMinimo);
                double inversionEntera = unidadesEnteras * costoMinimo;

                double proporcion = inversionEntera / montoMaximoPerfil;
                double retornoDeInversion = tasaRetorno * proporcion;

                retornoAcumulado += retornoDeInversion;
                presupuestoDisponible -= inversionEntera;
            }

            if (presupuestoDisponible > 0.0001 && presupuestoDisponible < costoMinimo) {

                double proporcionFraccional = presupuestoDisponible / montoMaximoPerfil;
                double retornoFraccional = tasaRetorno * proporcionFraccional;

                retornoAcumulado += retornoFraccional;
                presupuestoDisponible = 0;
                break;
            }
        }

        return retornoAcumulado;
    }

    private static List<Activo> ordenarPorEficiencia(int indiceInicial, Activo[] activos) {
        List<Activo> listaActivos = new ArrayList<>();

        for (int i = indiceInicial; i < activos.length; i++) {
            listaActivos.add(activos[i]);
        }

        listaActivos.sort((x, y) -> {
            double divisorX = Math.max(x.getMontoMinimo() * Math.max(x.getRiesgo(), 0.0001), 0.0001);
            double divisorY = Math.max(y.getMontoMinimo() * Math.max(y.getRiesgo(), 0.0001), 0.0001);
            
            double indiceX = x.getRetorno() / divisorX;
            double indiceY = y.getRetorno() / divisorY;

            return Double.compare(indiceY, indiceX);
        });

        return listaActivos;
    }
}
