
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class DownloadPalinsesto {

    // Metodo per leggere un file HTML
    public static String leggiHTML(String nomeFile)   throws Exception {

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
	
	 public static String nameOfDay (Date date) {

        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);

        String giorno = "";

        switch (dayOfWeek) {
            case 1:
                giorno = "dom";
                break;
            case 2:
                giorno = "lun";
                break;
            case 3:
                giorno = "mar";
                break;
            case 4:
                giorno = "mer";
                break;
            case 5:
                giorno = "gio";
                break;
            case 6:
                giorno = "ven";
                break;
            case 7:
                giorno = "sab";
                break;
        }
        return giorno;
    }
	
	public static String avantiXore(String hour, int delay) {
        
        String[] parts = hour.trim().split("\\.");

        Integer ora = (Integer.valueOf(parts[0]) + delay) % 24;
        String h;

        if(ora.toString().length()==1)
           h = "0" + ora.toString();
        else
            h = ora.toString();

        return h + ":" + parts[1];
    }
	
	
	

    public static void main(String[] args) {

		URL url;
		
        try {

            System.out.println("Inizio elaborazione...");
			//StringBuilder risultato = new StringBuilder();
			
			JSONArray risultato = new JSONArray();
            // 1. Lettura dei file HTML

            String jsonStr = leggiHTML("lista_canali.html");
				
			JSONArray mJsonArray = new JSONArray(jsonStr);

			Long msec1Day= Long.valueOf(24 * 60 * 60 * 1000);
			Date today = new Date();
			Date tomorrow = new Date(today.getTime() + msec1Day);
			String giorno = nameOfDay(today);
			String giornoDomani = nameOfDay(tomorrow);
		
			 for(int i=0; i < mJsonArray.length(); i++) {

                    //  Per ogni json prende url e scarica il contenuto
                    JSONObject job = (JSONObject) mJsonArray.get(i);
                    String jsonUrl = job.getString("url");
                    String chName = job.getString("canale");

                    try{

                        //Bitmap bitMp = Utility.getBitmapFromURL(Utility.urlCHImgFolder + chName + ".png");
                        //Utility.saveImageToSD(this, bitMp, "Oggintv/", chName, "png");

                        // Get URL content i-esimo elemento del Json
                        url = new URL(jsonUrl);
						URLConnection conn = url.openConnection();
						
						// Timeout connessione: 15 secondi
						conn.setConnectTimeout(15000);
						
						// Timeout lettura: 30 secondi
						conn.setReadTimeout(30000);
						
						BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream())
						);

                        String inputLine;
                        String wholeHtml = "", listaProg = "";
                       

                        if (jsonUrl.contains("guidatv.sky")) {

                            while ((inputLine = br.readLine()) != null) {

                                wholeHtml += inputLine;

                                if (inputLine.contains("\"" + giornoDomani + "\"") && inputLine.contains("pgiorno"))
                                    break;
                            }
                            br.close();

                            Document document = Jsoup.parse(wholeHtml);

                            Elements listaHour = document.select("div.c-channelList > table > tbody.ng-star-inserted > tr > td > time");
                            Elements listaP = document.select("div.c-channelList > table > tbody.ng-star-inserted > tr > td > a.c-channelList__name");

                            for (int k = 0; k < listaHour.size(); k++) {
                                String ora = avantiXore(listaHour.get(k).text().trim(), 1);
                                
                                if (k < listaP.size()) {
                                    listaProg += (ora + " - " + (listaP.get(k).text().trim().replace("-","")) + " ");
                                }
                            }

                        } else {
                          

                            while ((inputLine = br.readLine()) != null) {
                                wholeHtml += inputLine;
                            }
                            br.close();

                            Document document = Jsoup.parse(wholeHtml);

                            Elements listaP = document.select("div.sitv-listing-raw");
                            if (!listaP.isEmpty()) {
                                listaProg = listaP.text();
                            } else {
                                Elements listaH4 = document.select("h4");
                                if (!listaH4.isEmpty()) {
                                    listaProg = listaH4.get(0).ownText();
                                }
                            }
                        }

                        //Log.d(LOG_TAG, "Lista scaricata per il canale " + chName + ": " + listaProg);

                        if(listaProg.trim().length()>0){
							
						  // 2. Crea un oggetto JSON per il canale
						    JSONObject canale = new JSONObject();
						
						    canale.put("chName", chName);
						    canale.put("listaProg", listaProg);
						
						    // Aggiunge l'oggetto all'array JSON
						    risultato.put(canale);

							System.out.println("Canale completato: " + chName);
                          /*  ContentValues values = new ContentValues();
                            DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm:SS");
                            String now = df.format(today);
                            values.put(Contract.Palinsesto.COLUMN_CANALE_TV, chName);
                            values.put(Contract.Palinsesto.COLUMN_PROGRAMMAZIONE, listaProg);

                            if (lstUpd == null) {
                                Uri uri = getContentResolver().insert(urlPalinsestoTable, values);
                                if (uri != null) {
                                    Log.d(LOG_TAG, "INSERT in " + Contract.Palinsesto.TABLE_NAME + ": "
                                            + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName + ", " + Contract.Palinsesto.COLUMN_PROGRAMMAZIONE + ":" + listaProg);
                                } else {
                                    Log.e(LOG_TAG, " NO INSERT in " + Contract.Palinsesto.TABLE_NAME + " con " + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName);
                                }
                            } else {
                                Cursor c = getContentResolver().query(urlPalinsestoTable, null, chName, null, null);
                                boolean hasRow = false;
                                if (c != null) {
                                    try {
                                        if (c.moveToFirst()) {
                                            hasRow = true;
                                        }
                                    } finally {
                                        c.close();
                                    }
                                }
                                if (hasRow) {
                                    Integer rowNum = getContentResolver().update(urlPalinsestoTable, values, null, new String[]{chName});
                                    if (rowNum > 0)
                                        Log.d(LOG_TAG, "UPDATE in " + Contract.Palinsesto.TABLE_NAME + ": "
                                                + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName + ", " + Contract.Palinsesto.COLUMN_PROGRAMMAZIONE + ":" + listaProg);
                                    else
                                        Log.e(LOG_TAG, " NO UPDATE in " + Contract.Palinsesto.TABLE_NAME + " con " + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName);
                                } else {
                                    Uri uri = getContentResolver().insert(urlPalinsestoTable, values);
                                    if (uri != null) {
                                        Log.d(LOG_TAG, "INSERT in " + Contract.Palinsesto.TABLE_NAME + ": "
                                                + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName + ", " + Contract.Palinsesto.COLUMN_PROGRAMMAZIONE + ":" + listaProg);
                                    } else {
                                        Log.e(LOG_TAG, " NO INSERT in " + Contract.Palinsesto.TABLE_NAME + " con " + Contract.Palinsesto.COLUMN_CANALE_TV + ":" + chName);
                                    }
                                }
                            }*/
                        }
                    } catch (Exception e) {
                       
						  System.err.println("ERRORE nel canale: " + chName);
						    System.err.println("URL: " + jsonUrl);
						    System.err.println("Dettaglio: " + e.getMessage());
						    e.printStackTrace();
                    }
                }
		
	   
	      
	   

            // 3. Sovrascrittura del file finale

            Path file = Path.of("listaProgr.txt");

Files.writeString(
    file,
    risultato.toString(2),
    StandardCharsets.UTF_8
);

System.out.println(
    "listaProgr.txt aggiornato correttamente! Canali salvati: "
    + risultato.length()
);

System.out.flush();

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
