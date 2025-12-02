import java.util.*;

public class ExploradorBnB {

    private final Activo[] activos;
    private final PerfilCliente perfil;
    private final double[][] matrizCorrelaciones;
    private final Map<String, Integer> indicePorNombre;

    private double presupuesto;

    private double mejorRetornoEncontrado = Double.NEGATIVE_INFINITY;
    private NodoLigero mejorNodo = null;
    private PriorityQueue<NodoLigero> top3 = new PriorityQueue<>(Comparator.comparingDouble(NodoLigero::getValorRetorno));
    private long totalNodosGenerados = 0;

    public ExploradorBnB(Activo[] activos, PerfilCliente perfil, double[][] matrizCorrelaciones, Map<String, Integer> indicePorNombre, double presupuesto) {

        this.activos = activos;
        this.perfil = perfil;
        this.matrizCorrelaciones = matrizCorrelaciones;
        this.indicePorNombre = indicePorNombre;
        this.presupuesto = presupuesto;
    }

    public void resolver(NodoLigero raiz) {
        System.out.println("Ejecutando algoritmo de BnB optimizado...");

        PriorityQueue<NodoLigero> vivos = new PriorityQueue<>((a, b) -> Double.compare(b.getCotaSuperior(), a.getCotaSuperior()));
        vivos.add(raiz);

        if (perfil != null && perfil.getMontoMaximo() > 0) {
            this.presupuesto = perfil.getMontoMaximo();
        }

        long nodosExplorados = 0;
        long nodosPodados = 0;

        while (!vivos.isEmpty()) {
            NodoLigero actual = vivos.poll();
            nodosExplorados++;

            if (actual.getNivel() > activos.length)
                continue;
            if (actual.getCotaSuperior() <= mejorRetornoEncontrado) {
                nodosPodados++;
                continue;
            }

            int idx = actual.getNivel();
            if (idx >= activos.length) {
                if (ValidacionesService.esFactible(actual, perfil, activos, matrizCorrelaciones, presupuesto) && ValidacionesService.porcentajesValidos(actual, perfil, activos, presupuesto) && ValidacionesService.riesgoValido(actual, perfil, activos, matrizCorrelaciones)) {
                    double umbralRetorno = (perfil != null) ? perfil.getRetornoMinimo() : 0.0;
                    if (umbralRetorno <= 0.0 || actual.getValorRetorno() >= umbralRetorno - 0.001) {
                        guardarTop(actual);
                    }
                }
                continue;
            }

            Activo a = activos[idx];
            double restante = presupuesto - actual.getMontoAcumulado();
            if (a.getMontoMinimo() <= 0)
                continue;

            int cantidad = (int) Math.floor(restante / a.getMontoMinimo());

            double montoMaximoPerfil = (perfil != null && perfil.getMontoMaximo() > 0) ? perfil.getMontoMaximo() : presupuesto;

            int maximoUnidadesPorActivo = Math.min(cantidad, 12);
            for (int unidades = 0; unidades <= maximoUnidadesPorActivo; unidades++) {
                int unidadesRestantes = cantidad - unidades;
                double gananciaPotencial = unidadesRestantes * a.getRetorno();
                if (actual.getValorRetorno() + gananciaPotencial <= mejorRetornoEncontrado)
                    break;

                NodoLigero hijo = NodoUtils.agregarActivo(actual, idx, unidades, a, montoMaximoPerfil);

                if (!ValidacionesService.riesgoValido(hijo, perfil, activos, matrizCorrelaciones))
                    continue;
                if (hijo.getMontoAcumulado() > presupuesto + 0.001)
                    break;
                if (hijo.getCantidad(idx) > 40)
                    continue;
                if (!ValidacionesService.porcentajesValidos(hijo, perfil, activos, presupuesto))
                    continue;

                double umbralRetorno = (perfil != null) ? perfil.getRetornoMinimo() : 0.0;
                if (umbralRetorno > 0 && hijo.getValorRetorno() < umbralRetorno - 0.001)
                    continue;

                double estimacionConservadora = GreedyCotaInf.calcular(hijo, hijo.getNivel(), activos, presupuesto, montoMaximoPerfil, indicePorNombre, perfil);
                if (estimacionConservadora <= mejorRetornoEncontrado)
                    continue;

                if (estimacionConservadora > mejorRetornoEncontrado) {
                    guardarTop(hijo);
                }
                
                double estimacionOptimista = GreedyCotaSup.calcular(hijo, hijo.getNivel(), activos, presupuesto, montoMaximoPerfil);
                
                if (estimacionOptimista < estimacionConservadora)
                    continue;
                    
                if (estimacionOptimista > mejorRetornoEncontrado) {
                    hijo.setCotaSuperior(estimacionOptimista);
                    vivos.add(hijo);
                    totalNodosGenerados++;
                }
            }
        }

        System.out.println("Estadísticas de exploración:");
        System.out.println("  - Nodos explorados: " + nodosExplorados);
        System.out.println("  - Nodos podados: " + nodosPodados);
        System.out.println("  - Nodos generados: " + totalNodosGenerados);
        System.out.println("  - Eficiencia de poda: " + String.format("%.2f%%", (nodosPodados * 100.0 / (nodosExplorados + 1))));
    }

    private void guardarTop(NodoLigero n) {
        if (!ValidacionesService.riesgoValido(n, perfil, activos, matrizCorrelaciones) || !ValidacionesService.esFactible(n, perfil, activos, matrizCorrelaciones, presupuesto) || !ValidacionesService.porcentajesValidos(n, perfil, activos, presupuesto))
            return;

        for (NodoLigero existente : top3) {
            if (Arrays.equals(existente.getCantidades(), n.getCantidades())) {
                return;
            }
        }

        top3.add(n);
        if (top3.size() > 3)
            top3.poll();

        if (n.getValorRetorno() > mejorRetornoEncontrado) {
            mejorRetornoEncontrado = n.getValorRetorno();
            mejorNodo = n;
        }
    }

    public PriorityQueue<NodoLigero> getTop3() {
        return top3;
    }

    public NodoLigero getMejorNodo() {
        return mejorNodo;
    }
}

