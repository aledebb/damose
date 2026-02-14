package it.sapienza.damose.model.realtime;

import it.sapienza.damose.realtimefetch.SeatsStatus;

/**
 * Classe rappresentante entità veicolo e la sua posizione
 */
public class VehicleInfo {

    private String vehicleId;
    private String routeId;
    private String tripId;
    private double lon;
    private double lat;
    private long timestamp;
    private String stopId;
    private int direction;
    private String headSign;
    private short type;
    private SeatsStatus space;
    /**
     *
     * @param vehicleId
     * @param routeId
     * @param tripId
     * @param lon
     * @param lat
     * @param timestamp
     * @param direction
     * @param stopId
     * @param headSign
     * @param type
     * @param space
     */
    public VehicleInfo(String vehicleId, String routeId, String tripId, double lon, double lat, long timestamp,
                       int direction, String stopId, String headSign, short type, SeatsStatus space) {
        this.vehicleId = vehicleId;
        this.routeId = routeId;
        this.tripId = tripId;
        this.lon = lon;
        this.lat = lat;
        this.timestamp = timestamp;
        this.direction = direction;
        this.stopId = stopId;
        this.headSign = headSign;
        this.type = type;
        this.space = space;
    }
    /**
     *
     * @return id veicolo
     */
    public String getVehicleId() {return vehicleId;}
    /**
     *
     * @return route id
     */
    public String getRouteId() {return routeId;}
    /**
     *
     * @return trip id
     */
    public String getTripId() {return tripId;}
    /**
     *
     * @return longitudine
     */
    public double getLon() {return lon;}
    /**
     *
     * @return latitudine
     */
    public double getLat() {return lat;}
    /**
     *
     * @return tempo in cui il veicolo viene fetchato
     */
    public long getTimestamp() {return timestamp;}
    /**
     *
     * @return stop id
     */
    public String getStopId() {return stopId;}
    /**
     *
     * @return direzione
     */
    public int getDirection() {return direction;}
    /**
     *
     * @return Headsign
     */
    public String getHeadSign() {return headSign;}
    /**
     *
     * @return Tipo veicolo
     */
    public short getType() {return type;}
    /**
     *
     * @return Stato occupazione
     */
    public SeatsStatus getStatus() {return space;}
}
