package it.sapienza.damose.model.offline;

import java.time.LocalTime;

import org.jxmapviewer.viewer.GeoPosition;
/**
 * classe rappresentante il veicolo secondo dati statici
 */
public class StaticVehicleInfo {
    private final String routeId;
    private final String routeName;
    private final String tripId;
    private final String headsign;
    private final GeoPosition position;
    private final String currentStopName;
    private final String targetStopName;
    private final String targetStopId;
    private final LocalTime arrivalTime;
    private final short type;

    /**
     *
     * @param routeId id della linea
     * @param routeName nome della linea
     * @param tripId id del trip
     * @param headsign capolinea
     * @param position posizione
     * @param currentStopName nome della fermata attuale
     * @param targetStopName nome della fermata in cui è diretto
     * @param targetStopId id della fermata in cui è diretto
     * @param arrivalTime tempo di arrivo
     * @param type tipo del veicolo (se tram, treno, bus)
     */
    public StaticVehicleInfo(String routeId, String routeName, String tripId, String headsign,
                             GeoPosition position, String currentStopName,
                             String targetStopName, String targetStopId, LocalTime arrivalTime, short type) {
        this.routeId = routeId;
        this.routeName = routeName;
        this.tripId = tripId;
        this.headsign = headsign;
        this.position = position;
        this.currentStopName = currentStopName;
        this.targetStopName = targetStopName;
        this.targetStopId = targetStopId;
        this.arrivalTime = arrivalTime;
        this.type = type;
    }
    /**
     *
     * @return route id
     */
    public String getRouteId() { return routeId;}
    /**
     *
     * @return route name
     */
    public String getRouteName() { return routeName;}
    /**
     *
     * @return trip id
     */
    public String getTripId() { return tripId;}
    /**
     *
     * @return headsign
     */
    public String getHeadsign() { return headsign;}
    /**
     *
     * @return geoposition (posizione geografica)
     */
    public GeoPosition getPosition() { return position;}
    /**
     *
     * @return nome fermata corrente
     */
    public String getCurrentStopName() { return currentStopName;}
    /**
     *
     * @return nome prossima fermata
     */
    public String getTargetStopName() { return targetStopName;}
    /**
     *
     * @return id prossima fermata
     */
    public String getTargetStopId() { return targetStopId;}
    /**
     *
     * @return tempo di arrivo
     */
    public LocalTime getArrivalTime() { return arrivalTime;}
    /**
     *
     * @return tipo di veicolo
     */
    public short getType() { return type;}
}