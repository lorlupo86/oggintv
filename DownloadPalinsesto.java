
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class DownloadPalinsesto {

    // Metodo per leggere un file HTML
    public static String leggiHTML(String nomeFile)
            throws Exception {

        Path percorso = Path.of(nomeFile);

        if (!Files.exists(percorso)) {
            throw new Exception(
                "File non trovato: " + nomeFile
            );
        }

        return Files.readString(
            percorso,
            StandardCharsets.UTF_8
        );
    }

    public static void main(String[] args) {

        try {

            System.out.println("Inizio elaborazione...");

            // 1. Lettura dei file HTML

            String config =
                leggiHTML("config.html");

          /* String programmi =
                leggiHTML("programmi.html");

            String categorie =
                leggiHTML("categorie.html");

            String configurazione =
                leggiHTML("configurazione.html");*/


            // 2. Elaborazione dei dati

            StringBuilder risultato = new StringBuilder();
			risultato.append("prova cronjob - lettura file config.html");
			risultato.append("\n");
			risultato.append(config);
         
           /* risultato.append(programmi);
            risultato.append("\n");

            risultato.append(categorie);
            risultato.append("\n");

            risultato.append(configurazione);*/


            // 3. Sovrascrittura del file finale

            Path file = Path.of("listaProgr.txt");

            Files.writeString(
                file,
                risultato.toString(),
                StandardCharsets.UTF_8
            );

            System.out.println(
                "listaProgr.txt aggiornato correttamente!"
            );

        } catch (Exception e) {

            System.err.println(
                "Errore durante l'elaborazione: "
                + e.getMessage()
            );

            e.printStackTrace();

            System.exit(1);
        }
    }
}
