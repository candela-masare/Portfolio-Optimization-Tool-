import java.util.Map;

public class ValidacionesService { 
    private static final double FACTOR_TOLERANCIA_RIESGO = 3.5; 

    public static boolean riesgoValido(NodoLigero nodo, PerfilCliente perfil, Activo[] activos, double[][] matrizCorrelaciones) {

        if (perfil == null) return true;

        double max = perfil.getRiesgoMaximo();
        if (max <= 0) return true;

        double riesgo = RiesgoService.calcularRiesgo(nodo, activos, matrizCorrelaciones);

        if (Double.isNaN(riesgo) || riesgo < 0) return false;

        boolean esHoja = (nodo.getNivel() >= activos.length);

        double limiteConTolerancia = max * FACTOR_TOLERANCIA_RIESGO;
        double limiteAplicado = esHoja ? max : limiteConTolerancia;

        return riesgo <= limiteAplicado + 0.001;
    }

    public static boolean esFactible(NodoLigero nodo, PerfilCliente perfil, Activo[] activos, double[][] matrizCorrelaciones, double presupuesto) {

        if (nodo.getMontoAcumulado() > presupuesto + 0.001)
            return false;

        if (perfil != null) {

            double riesgo = RiesgoService.calcularRiesgo(nodo, activos, matrizCorrelaciones);
            if (riesgo > perfil.getRiesgoMaximo() + 0.001)
                return false;

            if (perfil.getRetornoMinimo() > 0 &&
                nodo.getValorRetorno() < perfil.getRetornoMinimo() - 0.001)
                return false;
        }

        if (NodoUtils.contarActivosDistintos(nodo) > 6)
            return false;

        return true;
    }
    
     //Verifica restricciones de diversificación 
    public static boolean porcentajesValidos(NodoLigero nodo, PerfilCliente perfil, Activo[] activos, double presupuesto) {

        if (perfil == null) return true;

        Map<String, Double> limitePorTipo = perfil.getDiversificacionTipo();
        Map<String, Double> limitePorSector = perfil.getDiversificacionSector();

        boolean noHayLimiteTipo = (limitePorTipo == null || limitePorTipo.isEmpty());
        boolean noHayLimiteSector = (limitePorSector == null || limitePorSector.isEmpty());
        if (noHayLimiteTipo && noHayLimiteSector) return true;

        Map<String, Double> inversionPorTipo = NodoUtils.inversionPorTipo(nodo, activos);
        Map<String, Double> inversionPorSector = NodoUtils.inversionPorSector(nodo, activos);

        double denominador = (nodo.getNivel() >= activos.length) ? Math.max(nodo.getMontoAcumulado(), 1.0) : Math.max(presupuesto, 1.0);

        boolean esSolucionCompleta = (nodo.getNivel() >= activos.length);

        //Valida restricciones por tipo
        if (!noHayLimiteTipo) {
            
            // rechaza tipos no permitidos (incluso en nodos intermedios)
            for (String tipoUtilizado : inversionPorTipo.keySet()) {
                if (!limitePorTipo.containsKey(tipoUtilizado) && inversionPorTipo.get(tipoUtilizado) > 0.001) {
                    return false;
                }
            }

            double sumaLimitesTipo = limitePorTipo.values().stream().mapToDouble(Double::doubleValue).sum();
            boolean sumaExacta = Math.abs(sumaLimitesTipo - 1.0) <= 0.001;

            if (esSolucionCompleta && sumaExacta) {

                for (var entrada : limitePorTipo.entrySet()) {
                    String tipoActivo = entrada.getKey();
                    double porcentajeEsperado = entrada.getValue();
                    double porcentajeReal = inversionPorTipo.getOrDefault(tipoActivo, 0.0) / denominador;
                    if (Math.abs(porcentajeReal - porcentajeEsperado) > 0.04) return false;
                }

            } else {

                for (var entrada : limitePorTipo.entrySet()) {
                    String tipoActivo = entrada.getKey();
                    double limiteMaximo = entrada.getValue();
                    double porcentajeActual = inversionPorTipo.getOrDefault(tipoActivo, 0.0) / denominador;
                    if (porcentajeActual > limiteMaximo + 0.001) return false;
                }
            }
        }

        //Valida restricciones por sector 
        if (!noHayLimiteSector) {
            
            // rechaza sectores no permitidos (incluso en nodos intermedios)
            for (String sectorUtilizado : inversionPorSector.keySet()) {
                if (!limitePorSector.containsKey(sectorUtilizado) && inversionPorSector.get(sectorUtilizado) > 0.001) {
                    return false;
                }
            }

            double sumaLimitesSector = limitePorSector.values().stream().mapToDouble(Double::doubleValue).sum();
            boolean esSumaExactaSector = Math.abs(sumaLimitesSector - 1.0) <= 0.001;

            if (esSolucionCompleta && esSumaExactaSector) {

                for (var entrada : limitePorSector.entrySet()) {
                    String nombreSector = entrada.getKey();
                    double porcentajeEsperado = entrada.getValue();
                    double porcentajeReal = inversionPorSector.getOrDefault(nombreSector, 0.0) / denominador;
                    if (Math.abs(porcentajeReal - porcentajeEsperado) > 0.025) return false;
                }

            } else {

                for (var entrada : limitePorSector.entrySet()) {
                    String nombreSector = entrada.getKey();
                    double limiteMaximo = entrada.getValue();
                    double porcentajeActual = inversionPorSector.getOrDefault(nombreSector, 0.0) / denominador;
                    if (porcentajeActual > limiteMaximo + 0.001) return false;
                }
            }
        }

        return true;
    }
}
