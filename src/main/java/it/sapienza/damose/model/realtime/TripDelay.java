package it.sapienza.damose.model.realtime;

import it.sapienza.damose.realtimefetch.TripStatusCodes;

/**
 * Classe rappresentante TripUpdate con i dati a noi essenziali
 */
public class TripDelay {

    private String routeId;
    private String tripId;
    private String stopId;
    private int delay;
    private int hour;
    private int dayOfWeek;
    private TripStatusCodes tripStatus;
    private TripStatusCodes stopStatus;
    private long time;
    /**
     *
     * @param routeId
     * @param tripId
     * @param stopId
     * @param delay
     * @param hour
     * @param dayOfWeek
     * @param tripStatus
     * @param stopStatus
     * @param time
     */
    public TripDelay(String routeId, String tripId, String stopId, int delay,
    		int hour, int dayOfWeek, TripStatusCodes tripStatus, TripStatusCodes stopStatus, long time) {
        this.routeId = routeId;
        this.tripId = tripId;
        this.stopId = stopId;
        this.delay = delay;
        this.hour = hour;
        this.dayOfWeek = dayOfWeek;
        this.tripStatus = tripStatus;
        this.stopStatus = stopStatus;
        this.time=time;

    }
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
     * @return stop id
     */
    public String getStopId() {return stopId;}
    /**
     *
     * @return ritardo
     */
    public int getDelay() {return delay;}
    /**
     *
     * @return ora
     */
    public int getHour() {return hour;}
    /**
     *
     * @return numero corrispondente il giorno della settimana
     */
    public int getDayOfWeek() {return dayOfWeek;}
    /**
     *
     * @return ritorna stato
     */
	public TripStatusCodes getTripStatus() {return tripStatus;}
	/**
	 *
	 * @return ritorna stato
	 */
	public TripStatusCodes getStopStatus() {return stopStatus;}
	/**
	 *
	 * @return ritorna il tempo UNIX
	 */
	public long getTime() {return time;}

}
