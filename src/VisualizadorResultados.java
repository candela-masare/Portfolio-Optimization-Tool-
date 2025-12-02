import java.util.*;

public class VisualizadorResultados {

    private Activo[] activos;
    private PerfilCliente perfil;
    private double[][] matrizCorrelaciones;

    public VisualizadorResultados(Activo[] activos, PerfilCliente perfil, double[][] matrizCorrelaciones) {
        this.activos = activos;
        this.perfil = perfil;
        this.matrizCorrelaciones = matrizCorrelaciones;
    }
   
    public void mostrarResultadosFinales(PriorityQueue<NodoLigero> top3) {
        System.out.println("\nMejores portfolios encontrados:");

        if (top3.isEmpty()) {
            System.out.println(" No se encuentran portfolios que cumplan con las preferencias!");
            return;
        }

        List<NodoLigero> mejores = new ArrayList<>(top3);
        mejores.sort((a, b) -> Double.compare(b.getValorRetorno(), a.getValorRetorno()));

        int pos = 1;
        for (NodoLigero n : mejores) {
            System.out.println("\n" + (pos == 1 ? "" : pos + "") + " Portafolio " + (pos == 1 ? "Óptimo" : "Alternativo " + pos));
            mostrarDetalle(n);
            pos++;
        }
    }

    private void mostrarDetalle(NodoLigero n) {
        double invertido = n.getMontoAcumulado();
        double retornoTotal = n.getValorRetorno();
        double riesgoTotal = RiesgoService.calcularRiesgo(n, activos, matrizCorrelaciones);
        double riesgoMax = (perfil != null) ? perfil.getRiesgoMaximo() : 0.0;

        System.out.println("  Retorno total estimado: " + String.format("%.2f", retornoTotal));
        System.out.println("  Riesgo total ajustado:  " + String.format("%.4f", riesgoTotal));
        if (perfil != null) {
            System.out.println("  Riesgo máximo del perfil: " + String.format("%.2f", riesgoMax));
        }
        System.out.println("  Costo total:            " + String.format("%.2f", invertido));

        Map<String, Integer> conteo = new HashMap<>();
        for (int i = 0; i < n.getCantidades().length; i++) {
            if (n.getCantidades()[i] > 0) {
                conteo.put(activos[i].getNombre(), n.getCantidades()[i]);
            }
        }
        System.out.println("  Composición: " + conteo);
    }


}
