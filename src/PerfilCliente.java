import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

public class PerfilCliente {
    private String tipoPerfil; 
    private double riesgoMaximo; 
    private double retornoMinimo; 
    private double montoMaximo;
    private int plazoAnios; 
    private Map<String, Double> diversificacionSector;
    private Map<String, Double> diversificacionTipo;   

    public PerfilCliente(String tipoPerfil, double riesgoMaximo, double retornoMinimo, double montoMaximo, int plazoAnios, Map<String, Double> diversificacionSector, Map<String, Double> diversificacionTipo) {
        this.tipoPerfil = tipoPerfil;
        this.riesgoMaximo = riesgoMaximo;
        this.retornoMinimo = retornoMinimo;
        this.montoMaximo = montoMaximo;
        this.plazoAnios = plazoAnios;
        this.diversificacionSector = normalizarKeys(diversificacionSector); //no se usa directamente el map que se recibe, sino una version con claves normalizadas
        this.diversificacionTipo   = normalizarKeys(diversificacionTipo);
    }

    private Map<String, Double> normalizarKeys(Map<String, Double> original) {
        Map<String, Double> out = new HashMap<>();
        if (original != null) {
            for (var e : original.entrySet()) {
                String keyNorm = Normalizer.normalize(e.getKey(), Normalizer.Form.NFD)
                        .replaceAll("\\p{M}", "")
                        .toLowerCase()
                        .trim();
                out.put(keyNorm, e.getValue());
            }
        }
        return out;
    }

    public String getTipoPerfil() { return tipoPerfil; }
    public void setTipoPerfil(String tipoPerfil) { this.tipoPerfil = tipoPerfil; }

    public double getRiesgoMaximo() { return riesgoMaximo; }
    public void setRiesgoMaximo(double riesgoMaximo) { this.riesgoMaximo = riesgoMaximo; }

    public double getRetornoMinimo() { return retornoMinimo; }
    public void setRetornoMinimo(double retornoMinimo) { this.retornoMinimo = retornoMinimo; }

    public double getMontoMaximo() { return montoMaximo; }
    public void setMontoMaximo(double montoMaximo) { this.montoMaximo = montoMaximo; }

    public int getPlazoAnios() { return plazoAnios; }
    public void setPlazoAnios(int plazoAnios) { this.plazoAnios = plazoAnios; }

    public Map<String, Double> getDiversificacionSector() { return diversificacionSector; }
    public void setDiversificacionSector(Map<String, Double> diversificacionSector) {
        this.diversificacionSector = normalizarKeys(diversificacionSector);
    }

    public Map<String, Double> getDiversificacionTipo() { return diversificacionTipo; }
    public void setDiversificacionTipo(Map<String, Double> diversificacionTipo) {
        this.diversificacionTipo = normalizarKeys(diversificacionTipo);
    }
}