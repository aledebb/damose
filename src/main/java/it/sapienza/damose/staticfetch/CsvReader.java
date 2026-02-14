package it.sapienza.damose.staticfetch;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe per lettura dai file txt
 */
public class CsvReader {
	/**
	 *
	 * @param inputStream
	 * @return ritorna i dati contenuti dai file txt da poter usare per creare oggetto dell'entità rappresentata dal file
	 * @throws IOException
	 */
	public static List<String[]> read(InputStream inputStream) throws IOException {
        List<String[]> rows = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
        	br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(line.split(","));
            }
        }
        catch(IOException e) {
        	System.err.println("errore nella lettura dei dati: "+e);
        }
        return rows;
    }
}
