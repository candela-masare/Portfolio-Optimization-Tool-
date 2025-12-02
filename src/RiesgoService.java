public class RiesgoService {

    public static double calcularRiesgo(NodoLigero nodo, Activo[] activos, double[][] matrizCorrelaciones) {

        //Aprovecha valor cacheado si existe
        if (nodo.getRiesgoCache() != null) {
            return nodo.getRiesgoCache();
        }

        // vector de montos invertidos por activo
        double[] montosInvertidos = NodoUtils.calcularMontos(nodo, activos);

        double capitalTotal = 0.0;
        for (double monto : montosInvertidos) capitalTotal += monto;

        if (capitalTotal <= 0.0001) {
            nodo.setRiesgoCache(0.0);
            return 0.0;
        }

        // pesos normalizados
        double[] pesos = new double[montosInvertidos.length];
        for (int i = 0; i < montosInvertidos.length; i++) {
            pesos[i] = montosInvertidos[i] / capitalTotal;
        }

        // fórmula de varianza del portafolio
        double varianza = 0.0;
        for (int i = 0; i < pesos.length; i++) {
            for (int j = 0; j < pesos.length; j++) {
                varianza += pesos[i] * matrizCorrelaciones[i][j] * pesos[j];
            }
        }

        //Desviación estándar escalada
        double riesgoCalculado = Math.sqrt(Math.max(varianza, 0.0)) * 100.0;

        nodo.setRiesgoCache(riesgoCalculado);
        return riesgoCalculado;
    }
   
}