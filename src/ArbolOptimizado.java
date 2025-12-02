import java.util.*;

public class ArbolOptimizado {
    private NodoLigero raiz;
    private Activo[] activos;
    private double presupuesto;
    private PerfilCliente perfil;
    private double[][] matrizCorrelaciones;
    private Map<String, Integer> indicePorNombre = new HashMap<>();
    private PriorityQueue<NodoLigero> top3;
    private VisualizadorResultados visualizador;

    public ArbolOptimizado(String rutaActivos, String rutaMatriz, double presupuesto, PerfilCliente perfil) {
        this.perfil = perfil;
        this.presupuesto = presupuesto;

        if (perfil != null && perfil.getMontoMaximo() > 0) {
            this.presupuesto = perfil.getMontoMaximo();
        }

        Activo[] todosActivos = CargaArchivo.loadActivos(rutaActivos);
        double[][] matrizCompleta = CargaArchivo.loadMatriz(rutaMatriz, todosActivos);
        this.activos = ActivosPrefiltrador.prefiltrar(todosActivos, perfil, this.presupuesto);

        System.out.println("Pre-filtrado: " + todosActivos.length + " activos → " + this.activos.length + " activos válidos");

        for (int i = 0; i < activos.length; i++) {
            indicePorNombre.put(activos[i].getNombre(), i);
        }

        Map<String, Integer> indiceOriginal = new HashMap<>();
        for (int i = 0; i < todosActivos.length; i++) {
            indiceOriginal.put(todosActivos[i].getNombre(), i);
        }

        int n = activos.length;
        this.matrizCorrelaciones = new double[n][n];
        for (int i = 0; i < n; i++) {
            int idxOrig_i = indiceOriginal.get(activos[i].getNombre());
            for (int j = 0; j < n; j++) {
                int idxOrig_j = indiceOriginal.get(activos[j].getNombre());
                this.matrizCorrelaciones[i][j] = matrizCompleta[idxOrig_i][idxOrig_j];
            }
        }

        this.visualizador = new VisualizadorResultados(activos, perfil, matrizCorrelaciones);
        this.raiz = crearRaiz();
    }

    private NodoLigero crearRaiz() {
        NodoLigero raiz = new NodoLigero(0, new int[activos.length], 0.0, 0.0, perfil);
        double montoMaximo = (perfil != null && perfil.getMontoMaximo() > 0) ? perfil.getMontoMaximo() : presupuesto;

        raiz.setCotaSuperior(GreedyCotaSup.calcular(raiz, 0, activos, presupuesto, montoMaximo));
        return raiz;
    }

    public void resolver() {
        ExploradorBnB explorador = new ExploradorBnB(activos, perfil, matrizCorrelaciones, indicePorNombre, presupuesto);

        explorador.resolver(raiz);

        this.top3 = explorador.getTop3();
    }

    public void mostrarResultadosFinales() {
        visualizador.mostrarResultadosFinales(top3);
    }
}
