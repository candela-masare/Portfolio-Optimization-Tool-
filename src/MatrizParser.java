import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatrizParser {

    
    public static double[][] parse(List<String[]> rows, Activo[] activos) {

        // índice por nombre de acción
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < activos.length; i++) {
            index.put(activos[i].getNombre(), i);
        }

        String[] header = rows.get(0);

        int n = activos.length;
        double[][] S = new double[n][n]; 

        //Mapeo de columnas CSV 
        int[] mapCol = new int[header.length - 1];

        for (int c = 1; c < header.length; c++) {
            String name = header[c].trim();
            Integer idx = index.get(name);
            if (idx == null) {
                throw new RuntimeException("Matriz header no concuerda con activo: " + name);
            }
            mapCol[c - 1] = idx;
        }

        for (int r = 1; r < rows.size(); r++) {
            String[] row = rows.get(r);
            String rowName = row[0];

            Integer i = index.get(rowName);
            if (i == null) {
                throw new RuntimeException("Matriz fila no concuerda con activo: " + rowName);
            }

            for (int c = 1; c < row.length; c++) {
                int j = mapCol[c - 1];
                S[i][j] = Double.parseDouble(row[c]);
            }
        }

        return S;
    }
}
