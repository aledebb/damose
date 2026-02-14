package it.sapienza.damose.model;

import java.time.LocalTime;
/**
 *  Classe rappresentante l'entità orario fermata
 */
public class StopTime {
    private String tripId;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private String stopId;
    private int stopSequence;
    /**
     *
     * @param tripId
     * @param arrivalTime
     * @param departureTime
     * @param stopId
     * @param stopSequence
     */
    public StopTime(String tripId, LocalTime arrivalTime, LocalTime departureTime, String stopId, int stopSequence) {
        this.tripId = tripId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopId = stopId;
        this.stopSequence = stopSequence;
    }
    /**
     *
     * @return
     */
    public String getTripId() {return tripId;}
    /**
     *
     * @return
     */
    public LocalTime getArrivalTime() {return arrivalTime;}
    /**
     *
     * @return
     */
    public LocalTime getDepartureTime() {return departureTime;}
    /**
     *
     * @return
     */
    public String getStopId() {return stopId;}
    /**
     *
     * @return
     */
    public int getStopSequence() {return stopSequence;}
}
