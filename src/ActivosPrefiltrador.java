import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActivosPrefiltrador {

    public static Activo[] prefiltrar(Activo[] todosActivos, PerfilCliente perfil, double presupuesto) {

        List<Activo> filtradas = new ArrayList<>();

        double densidadPromedio = 0;
        double riesgoPromedio = 0;
        int contador = 0;

        for (Activo a : todosActivos) {
            if (a.getMontoMinimo() > 0) {
                densidadPromedio += a.getRetorno() / a.getMontoMinimo();
                riesgoPromedio += a.getRiesgo();
                contador++;
            }
        }

        if (contador > 0) {
            densidadPromedio /= contador;
            riesgoPromedio /= contador;
        }

        double densidadMinima = densidadPromedio * 0.1;
        double riesgoMaximoIndividual = (perfil != null && perfil.getRiesgoMaximo() > 0) ? perfil.getRiesgoMaximo() * 2.0 : riesgoPromedio * 3.0;

        Map<String, Double> limitesTipo = (perfil != null) ? perfil.getDiversificacionTipo() : null;
        boolean hayLimitesTipo = (limitesTipo != null && !limitesTipo.isEmpty());

        for (Activo a : todosActivos) {

            if (a.getMontoMinimo() > presupuesto) continue;

            if (a.getMontoMinimo() <= 0) continue;

            if (hayLimitesTipo) {
                String tipoNormalizado = a.getTipo().toLowerCase().trim();
                if (!limitesTipo.containsKey(tipoNormalizado) || limitesTipo.get(tipoNormalizado) <= 0) {
                    continue;
                }
            }

            double densidad = a.getRetorno() / a.getMontoMinimo();
            if (densidad < densidadMinima) continue;

            if (perfil != null && a.getRiesgo() > riesgoMaximoIndividual) continue;

            if (a.getRetorno() <= 0) continue;

            filtradas.add(a);
        }

        if (filtradas.size() < 10 && todosActivos.length > 10) {
            System.out.println("Pre-filtrado muy agresivo, usando todos los activos");
            return todosActivos;
        }

        return filtradas.toArray(new Activo[0]);
    }
}
