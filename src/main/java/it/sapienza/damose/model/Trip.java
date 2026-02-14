package it.sapienza.damose.model;
/**
 * Classe rappresentante entità trip(viaggio)
 */
public class Trip {
    private String tripId;
    private String routeId;
    private String serviceId;
    private String headsign;
    private int directionId;
    private String shapeId;

    /**
     *
     * @param tripId
     * @param routeId
     * @param serviceId
     * @param headsign
     * @param directionId
     * @param shapeId
     */
    public Trip(String tripId, String routeId, String serviceId, String headsign, int directionId, String shapeId) {
        this.tripId = tripId;
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.headsign = headsign;
        this.directionId = directionId;
        this.shapeId = shapeId;
    }
	/**
	 *
	 * @return
	 */
	public String getShapeId() {return shapeId;}
	/**
	 *
	 * @return
	 */
	public String getTripId() {return tripId;}
	/**
	 *
	 * @return
	 */
	public String getRouteId() {return routeId;}
	/**
	 *
	 * @return
	 */
	public String getServiceId() {return serviceId;}
	/**
	 *
	 * @return
	 */
	public String getHeadsign() {return headsign;}
	/**
	 *
	 * @return
	 */
	public int getDirection() {return directionId;}
}
