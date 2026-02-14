package it.sapienza.damose.realtimefetch;

import java.util.ArrayList;
import java.util.List;

import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
/**
 * Classe per liste thread safe dei veicoli/tripupdates real time
 */
public class RealTimeData {

    private static List<VehicleInfo> vehiclesData = new ArrayList<>();
    private static List<TripDelay> delaysData = new ArrayList<>();
    /**
     * Aggiorna le liste
     * @param vehicles
     * @param delays
     */
    public static synchronized void updateData(List<VehicleInfo> vehicles, List<TripDelay> delays) {
        vehiclesData = vehicles;
        delaysData = delays;
    }
    /**
     *
     * @return lista veicoli
     */
    public static synchronized List<VehicleInfo> getVehicles() {
        return new ArrayList<>(vehiclesData);
    }
    /**
     *
     * @return lista trips
     */
    public static synchronized List<TripDelay> getDelays() {
        return new ArrayList<>(delaysData);
    }

}