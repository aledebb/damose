package it.sapienza.damose.staticfetch;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
/**
 * Classe per formattare i valori Data
 */
public class TimeFormatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    /**
     * Metodo per formattare correttamente la stringa passata in input
     * @param timeStr stringa contenente il valore
     * @return LocalTime rappresentante l'orario passato come stringa
     */
    public static LocalTime parseTime(String timeStr) {
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        int second = Integer.parseInt(parts[2]);
        hour = hour % 24;
        return LocalTime.of(hour, minute, second);
    }


}
