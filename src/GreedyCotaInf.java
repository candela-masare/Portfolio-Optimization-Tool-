import java.util.*;

public class GreedyCotaInf {

    public static double calcular(NodoLigero base, int idx, Activo[] activos, double presupuesto, double montoMaximoPerfil, Map<String,Integer> indicePorNombre, PerfilCliente perfil) {

        double restante = presupuesto - base.getMontoAcumulado();
        double valor = base.getValorRetorno();

        int[] cantidades = base.getCantidades().clone();

        Set<String> distintos = new HashSet<>();
        for (int i = 0; i < cantidades.length; i++) {
            if (cantidades[i] > 0) {
                distintos.add(activos[i].getNombre());
            }
        }

        if (montoMaximoPerfil <= 0) montoMaximoPerfil = presupuesto;

        List<Activo> ordenados = ordenarActivos(idx, activos);

        for (Activo a : ordenados) {
            if (distintos.size() >= 3) break;

            double costo = a.getMontoMinimo();
            if (restante < costo || costo <= 0) continue;

            int j = indicePorNombre.get(a.getNombre());

            int[] cantidadesTemp = cantidades.clone();
            cantidadesTemp[j]++;
            NodoLigero nodoTemp = new NodoLigero(base.getNivel(), cantidadesTemp, base.getMontoAcumulado() + costo, valor, perfil);
            
            if (!ValidacionesService.porcentajesValidos(nodoTemp, perfil, activos, presupuesto)) {
                continue;
            }

            double porc = costo / montoMaximoPerfil;
            double retornoPond = a.getRetorno() * porc;

            cantidades[j]++;
            valor += retornoPond;
            restante -= costo;

            distintos.add(a.getNombre());
        }

        if (distintos.size() < 3) {
            return (base.getNivel() >= activos.length) ? Double.NEGATIVE_INFINITY : valor;
        }

        for (Activo a : ordenados) {
            double costo = a.getMontoMinimo();
            if (costo <= 0 || restante < costo) continue;

            boolean esActivoNuevo = !distintos.contains(a.getNombre());

            if (distintos.size() >= 6 && esActivoNuevo)
                continue;

            int j = indicePorNombre.get(a.getNombre());

            while (restante >= costo) {

                double porc = costo / montoMaximoPerfil;
                double retornoPond = a.getRetorno() * porc;

                int[] cantidadesTemp = cantidades.clone();
                cantidadesTemp[j]++;
                double valorTemp = valor + retornoPond;
                double montoTemp = presupuesto - restante + costo;
                NodoLigero nodoTemp = new NodoLigero(base.getNivel(), cantidadesTemp, montoTemp, valorTemp, perfil);
                
                if (!ValidacionesService.porcentajesValidos(nodoTemp, perfil, activos, presupuesto)) {
                    break;
                }

                cantidades[j]++;
                valor += retornoPond;
                restante -= costo;

                distintos.add(a.getNombre());

                if (cantidades[j] >= 15) break;
            }
        }

        return valor;
    }

    private static List<Activo> ordenarActivos(int indiceInicio, Activo[] activos) {
        List<Activo> listaActivosDisponibles = new ArrayList<>();

        for (int i = indiceInicio; i < activos.length; i++) {
            listaActivosDisponibles.add(activos[i]);
        }

        listaActivosDisponibles.sort((a, b) -> {
            double riesgoSeguroA = Math.max(a.getRiesgo(), 0.0001);
            double riesgoSeguroB = Math.max(b.getRiesgo(), 0.0001);
            
            double divisorA = Math.max(a.getMontoMinimo() * riesgoSeguroA, 0.0001);
            double divisorB = Math.max(b.getMontoMinimo() * riesgoSeguroB, 0.0001);
            
            double ratioA = a.getRetorno() / divisorA;
            double ratioB = b.getRetorno() / divisorB;

            return Double.compare(ratioB, ratioA);
        });

        return listaActivosDisponibles;
    }
}