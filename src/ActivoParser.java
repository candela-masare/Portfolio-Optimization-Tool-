public class ActivoParser { 
    
    public static Activo parse(String[] a) {

        String nombre   = a[0]; 
        double retorno  = Double.parseDouble(a[1]); 

        double riesgo   = (a.length > 2 && !a[2].isEmpty()) ? Double.parseDouble(a[2]) : 0.0; 

        double montoMin = Double.parseDouble(a[3]);

        String tipo     = (a.length > 4) ? a[4] : "NA"; 
        String sector   = (a.length > 5) ? a[5] : "NA"; 

        return new Activo(nombre, retorno, riesgo, montoMin, tipo, sector); 
    }
}
