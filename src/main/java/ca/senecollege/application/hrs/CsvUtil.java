package ca.senecollege.application.hrs;

import java.io.FileWriter;
import java.util.List;

public class CsvUtil {

    public static void write(String filename, List<String[]> rows) throws Exception {
        try (FileWriter writer = new FileWriter(filename)) {
            for (String[] row : rows) {
                writer.write(String.join(",", row));
                writer.write("\n");
            }
        }
    }
}
