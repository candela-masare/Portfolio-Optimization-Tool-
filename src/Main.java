import java.util.*;

public class Main {
    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            InterfazUsuario ui = new InterfazUsuario(entrada);
            
            ui.mostrarTitulo();
            
            double presupuesto = ui.solicitarPresupuesto();
            
            int opcionPerfil = ui.seleccionarPerfil();
            
            double riesgoMax = 0, retornoMin = 0;
            if (opcionPerfil == 6) {
                InterfazUsuario.ConfiguracionPersonalizada config = ui.solicitarConfiguracionPersonalizada();
                riesgoMax = config.getRiesgoMaximo();
                retornoMin = config.getRetornoMinimo();
            }
    
            Map<String, Double> limiteTipo = ui.solicitarLimitesPorTipo();
            
            Map<String, Double> limiteSector = ui.solicitarLimitesPorSector();
            
            PerfilCliente perfil = crearPerfil(opcionPerfil, presupuesto, limiteTipo, limiteSector, riesgoMax, retornoMin);
            
            ui.mostrarResumenPerfil(perfil, presupuesto);
            
            resolverOptimizacion(ui, presupuesto, perfil);
            
            ui.mostrarFinalizacion();
        }
    }
    
    ///optimización 
    private static void resolverOptimizacion(InterfazUsuario ui, double presupuesto, PerfilCliente perfil) {
        String rutaActivos = "lib/activos_financieros_60.csv";
        String rutaCorrel = "lib/correlaciones_60.csv";
        
        ui.mostrarInicioProcesamiento();
        
        try {
            ArbolOptimizado arbol = new ArbolOptimizado(rutaActivos, rutaCorrel, presupuesto, perfil);
            arbol.resolver();
            arbol.mostrarResultadosFinales();
        } catch (Exception e) {
            ui.mostrarError("No se pudo procesar", e);
        }
    }

    private static PerfilCliente crearPerfil(int opcion, double presupuesto, Map<String, Double> limiteTipo, Map<String, Double> limiteSector, double riesgoMax, double retornoMin) {
        double riesgo = riesgoMax;
        double retorno = retornoMin;
        String tipo = "";

        switch (opcion) {
            case 1: 
                tipo = "Conservador"; 
                riesgo = 20.0; 
                retorno = 0.10;
                break;
            case 2: 
                tipo = "Moderadamente conservador"; 
                riesgo = 30.0; 
                retorno = 0.12;
                break;
            case 3: 
                tipo = "Moderado"; 
                riesgo = 40.0; 
                retorno = 0.14;
                break;
            case 4: 
                tipo = "Moderadamente agresivo"; 
                riesgo = 50.0; 
                retorno = 0.16;
                break;
            case 5: 
                tipo = "Agresivo"; 
                riesgo = 60.0; 
                retorno = 0.18;
                break;
            case 6: 
                tipo = "Personalizado"; 
                break;
            default: 
                throw new IllegalArgumentException("Opcion invalida.");
        }

        return new PerfilCliente(tipo, riesgo, retorno, presupuesto, 3, limiteSector, limiteTipo);
    }
}
