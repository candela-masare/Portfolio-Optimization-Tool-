public class NodoLigero {
    private final int nivel;
    private final int[] cantidades; 
    private final double montoAcumulado;
    private final double valorRetorno;
    private double cotaSuperior;
    private Double riesgoCache; 
    private final PerfilCliente perfil;

    public NodoLigero(int nivel, int[] cantidades, double montoAcumulado, double valorRetorno, PerfilCliente perfil) {
        this.nivel = nivel;
        this.cantidades = cantidades;
        this.montoAcumulado = montoAcumulado;
        this.valorRetorno = valorRetorno;
        this.perfil = perfil;
        this.cotaSuperior = -Double.MAX_VALUE;
        this.riesgoCache = null;
    }

    public NodoLigero crearCopia() {
        int[] copiaCantig = cantidades.clone();
        NodoLigero copia = new NodoLigero(nivel, copiaCantig, montoAcumulado, valorRetorno, perfil);
        copia.cotaSuperior = this.cotaSuperior;
        copia.riesgoCache = this.riesgoCache;
        return copia;
    }

    public int getNivel() { return nivel; }
    public int[] getCantidades() { return cantidades; }
    public double getMontoAcumulado() { return montoAcumulado; }
    public double getValorRetorno() { return valorRetorno; }
    public double getCotaSuperior() { return cotaSuperior; }
    public void setCotaSuperior(double cotaSuperior) { this.cotaSuperior = cotaSuperior; }
    public PerfilCliente getPerfil() { return perfil; }
    public Double getRiesgoCache() { return riesgoCache; }
    public void setRiesgoCache(double riesgo) { this.riesgoCache = riesgo; }
    public int getCantidad(int indiceActivo) {
        return cantidades[indiceActivo];
    }
}
