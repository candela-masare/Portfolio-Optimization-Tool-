import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class CargaArchivo {

    public static List<String[]> readCSV(String path) {
        try {
            return Files.lines(Paths.get(path))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(line -> line.split("[;,]"))
                    .map(parts -> Arrays.stream(parts)
                            .map(String::trim)
                            .toArray(String[]::new))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo CSV: " + path, e);
        }
    }

    public static Activo[] loadActivos(String pathActivos) {
        List<String[]> rows = readCSV(pathActivos);

        List<Activo> out = new ArrayList<>();
        for (int r = 1; r < rows.size(); r++) {
            out.add(ActivoParser.parse(rows.get(r)));
        }
        return out.toArray(new Activo[0]);
    }

    public static double[][] loadMatriz(String pathSigma, Activo[] activos) {
        List<String[]> rows = readCSV(pathSigma);
        return MatrizParser.parse(rows, activos);
}

}