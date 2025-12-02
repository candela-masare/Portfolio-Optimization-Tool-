public class Activo {
    String nombre;
    double  retorno;
    double  riesgo;
    double  montoMinimo;
    String tipo;
    String sector;

    public Activo(String nombre, double  retorno, double  riesgo, double  montoMinimo, String tipo, String sector) {
        this.nombre = nombre;
        this.retorno = retorno;
        this.riesgo = riesgo;
        this.montoMinimo = montoMinimo;
        this.tipo = normalizarClave(tipo);
        this.sector = normalizarClave(sector);
    }
    
    private String normalizarClave(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        String sinAcentos = texto
            .replace("á", "a").replace("é", "e").replace("í", "i")
            .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
            .replace("Á", "a").replace("É", "e").replace("Í", "i")
            .replace("Ó", "o").replace("Ú", "u").replace("Ñ", "n")
            .replace("ü", "u").replace("Ü", "u");
        return sinAcentos.toLowerCase().trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getRetorno() {
        return retorno;
    }

    public void setRetorno(double  retorno) {
        this.retorno = retorno;
    }

    public double getRiesgo() {
        return riesgo;
    }

    public void setRiesgo(float riesgo) {
        this.riesgo = riesgo;
    }

    public double getMontoMinimo() {
        return montoMinimo;
    }

    public void setMontoMinimo(double montoMinimo) {
        this.montoMinimo = montoMinimo;
    }

    public void setTipo(String tipo) {
        this.tipo = normalizarClave(tipo);
    }

    public String getTipo() {
        return tipo;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = normalizarClave(sector);
    }
}
