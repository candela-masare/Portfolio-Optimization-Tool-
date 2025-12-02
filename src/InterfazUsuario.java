import java.util.*;

public class InterfazUsuario {
    
    private final Scanner scanner;
    
    public InterfazUsuario(Scanner scanner) {
        this.scanner = scanner;
    }
    
    public void mostrarTitulo() {
        System.out.println("OPTIMIZADOR DE PORTAFOLIO DE INVERSIONES");
    }
    
    public double solicitarPresupuesto() {
        System.out.print("  Ingresa tu presupuesto total: $");
        return leerDoubleValido();
    }
    
    public int seleccionarPerfil() {
        System.out.println("\nSELECCION DE PERFIL DE INVERSION:");
        System.out.println("  1) Conservador                 (Riesgo ≤20, Retorno ≥10%)");
        System.out.println("  2) Moderadamente conservador   (Riesgo ≤30, Retorno ≥12%)");
        System.out.println("  3) Moderado                    (Riesgo ≤40, Retorno ≥14%)");
        System.out.println("  4) Moderadamente agresivo      (Riesgo ≤50, Retorno ≥16%)");
        System.out.println("  5) Agresivo                    (Riesgo ≤60, Retorno ≥18%)");
        System.out.println("  6) Personalizado");
        System.out.print("\n  Opcion: ");
        return leerEnteroValido(1, 6);
    }
    
    public ConfiguracionPersonalizada solicitarConfiguracionPersonalizada() {
        System.out.println("\n  Configuracion personalizada:");
        System.out.print("Ingrese el riesgo maximo permitido: ");
        double riesgo = leerDoubleRango(0, 100);
        System.out.print("Ingrese el retorno minimo deseado: ");
        double retorno = leerDoubleRango(0, 1);
        return new ConfiguracionPersonalizada(riesgo, retorno);
    }
    
    public Map<String, Double> solicitarLimitesPorTipo() {
        System.out.println("\nDIVERSIFICACION POR TIPO DE ACTIVO:");
        System.out.print(" Limitar tipo de activo? s/n: ");
        
        if (!leerSiNo()) {
            System.out.println("Sin limites por tipo (diversificacion libre)");
            return new HashMap<>();
        }
        
        Map<String, Double> limites = new HashMap<>();
        boolean valido = false;
        
        while (!valido) {
            limites.clear();
            System.out.println("\n  Ingresa los limites en porcentaje (pueden sumar ≤100)");
            
            limites.putAll(solicitarPorcentaje("Acciones", "accion"));
            limites.putAll(solicitarPorcentaje("Bonos Soberanos", "bono soberano"));
            limites.putAll(solicitarPorcentaje("Obligaciones Negociables", "obligacion negociable"));
            limites.putAll(solicitarPorcentaje("ETFs", "etf"));
            limites.putAll(solicitarPorcentaje("CEDEARs", "cedear"));
            limites.putAll(solicitarPorcentaje("Otros", "otros"));
            
            double suma = limites.values().stream().mapToDouble(Double::doubleValue).sum() * 100;
            System.out.println("\nTotal asignado: " + String.format("%.1f%%", suma));
            
            if (suma > 100) {
                System.out.println("Supera el 100%. Ingrese otros valores.");
            } else {
                valido = true;
            }
        }
        
        return limites;
    }
    
    public Map<String, Double> solicitarLimitesPorSector() {
        System.out.println("\nDIVERSIFICACION POR SECTOR:");
        System.out.print("  Limitar tipo de sector economico? s/n: ");
        
        if (!leerSiNo()) {
            System.out.println("Sin limites por sector (diversificacion libre)");
            return new HashMap<>();
        }
        
        Map<String, Double> limites = new HashMap<>();
        boolean valido = false;
        
        while (!valido) {
            limites.clear();
            System.out.println("\n  Ingresa los limites en porcentaje");
            
            limites.putAll(solicitarPorcentaje("Tecnologia", "tecnologia"));
            limites.putAll(solicitarPorcentaje("Energia", "energia"));
            limites.putAll(solicitarPorcentaje("Finanzas", "finanzas"));
            limites.putAll(solicitarPorcentaje("Salud", "salud"));
            limites.putAll(solicitarPorcentaje("Agro", "agro"));
            limites.putAll(solicitarPorcentaje("Consumo", "consumo"));
            limites.putAll(solicitarPorcentaje("Otros", "otros"));
            
            double suma = limites.values().stream().mapToDouble(Double::doubleValue).sum() * 100;
            System.out.println("\nTotal asignado: " + String.format("%.1f%%", suma));
            
            if (suma > 100) {
                System.out.println("ADVERTENCIA: La suma supera el 100%");
            } else {
                valido = true;
            }
        }
        
        return limites;
    }
    
    public void mostrarResumenPerfil(PerfilCliente perfil, double presupuesto) {
        System.out.println("\nBusqueda de portafolio optimo con las siguientes configuraciones:\n");
        
        System.out.println("Perfil:");
        System.out.println("Presupuesto:");
        System.out.println("Riesgo maximo:");
        System.out.println("Retorno minimo:");
        
        if (perfil.getDiversificacionTipo() != null && !perfil.getDiversificacionTipo().isEmpty()) {
            System.out.println("Limites por tipo de activo:");
            for (var entry : perfil.getDiversificacionTipo().entrySet()) {
                String nombre = entry.getKey().toUpperCase();
                String porcentaje = String.format("%.0f%%", entry.getValue() * 100);
                System.out.println(nombre + ": " + porcentaje);
            }
        }
        
        if (perfil.getDiversificacionSector() != null && !perfil.getDiversificacionSector().isEmpty()) {
            System.out.println("Limites por sector economico:");
            for (var entry : perfil.getDiversificacionSector().entrySet()) {
                String nombre = entry.getKey().toUpperCase();
                String porcentaje = String.format("%.0f%%", entry.getValue() * 100);
                System.out.println(nombre + ": " + porcentaje);
            }
        }
    }
    
    public void mostrarInicioProcesamiento() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println(" Procesando portafolios optimos...");
        System.out.println("═".repeat(60) + "\n");
    }
    
    public void mostrarFinalizacion() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println(" Optimizacion finalizada.");
        System.out.println("═".repeat(60));
    }
    
    public void mostrarError(String mensaje, Exception e) {
        System.err.println("\n[ERROR] " + mensaje + ": " + e.getMessage());
        e.printStackTrace(); //debug
    }
    
    private double leerDoubleValido() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                double valor = Double.parseDouble(input);
                if (valor > 0) return valor;
                System.out.print("  [ERROR] Debe ser mayor a 0. Intenta de nuevo: ");
            } catch (NumberFormatException e) {
                System.out.print("  [ERROR] Entrada invalida. Ingresa un numero: ");
            }
        }
    }
    
    private double leerDoubleRango(double min, double max) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                double valor = Double.parseDouble(input);
                if (valor >= min && valor <= max) return valor;
                System.out.print("  [ERROR] Debe estar entre " + min + " y " + max + ". Intenta: ");
            } catch (NumberFormatException e) {
                System.out.print("  [ERROR] Entrada invalida. Ingresa un numero: ");
            }
        }
    }
    
    private int leerEnteroValido(int min, int max) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                int valor = Integer.parseInt(input);
                if (valor >= min && valor <= max) return valor;
                System.out.print("  [ERROR] Opcion invalida. Elige entre " + min + " y " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("  [ERROR] Entrada invalida. Ingresa un numero: ");
            }
        }
    }
    
    private boolean leerSiNo() {
        while (true) {
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("s") || input.equals("si")) return true;
            if (input.equals("n") || input.equals("no")) return false;
            System.out.print("  [ERROR] Responde 's' o 'n': ");
        }
    }
    
    private Map<String, Double> solicitarPorcentaje(String nombreVisible, String clave) {
        Map<String, Double> resultado = new HashMap<>();
        System.out.print("     " + nombreVisible + " (%): ");
        double valor = leerDoubleRango(0, 100);
        if (valor > 0) {
            resultado.put(clave, valor / 100.0);
        }
        return resultado;
    }
    
    public static class ConfiguracionPersonalizada {
        private final double riesgoMaximo;
        private final double retornoMinimo;
        
        public ConfiguracionPersonalizada(double riesgoMaximo, double retornoMinimo) {
            this.riesgoMaximo = riesgoMaximo;
            this.retornoMinimo = retornoMinimo;
        }
        
        public double getRiesgoMaximo() { return riesgoMaximo; }
        public double getRetornoMinimo() { return retornoMinimo; }
    }
}
