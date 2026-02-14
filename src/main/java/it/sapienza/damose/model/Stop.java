 package it.sapienza.damose.model;
/**
 * Classe rappresentante l'entità fermata
 */
public class Stop {
    private String stopId;
    private String stopName;
    private double stopLat;
    private double stopLon;
    /**
     *
     * @param stopId
     * @param stopName
     * @param stopLat
     * @param stopLon
     */
    public Stop(String stopId, String stopName, double stopLat, double stopLon) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
    }
    /**
     *
     * @return
     */
    public String getStopId() {return stopId;}
    /**
     *
     * @return
     */
    public String getStopName() {return stopName;}
    /**
     *
     * @return
     */
    public double getLat() {return stopLat;}
    /**
     *
     * @return
     */
    public double getLon() {return stopLon;}
}
