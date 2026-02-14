package it.sapienza.damose.model;
/**
 * Classe rappresentante entità Linea
 */
public class Route {
    private String routeId;
    private String shortName;
    private String longName;
    private short routeType; // 0 = Tram, 1 = Metro, 3 = Bus, ecc.
    /**
     *
     * @param routeId
     * @param shortName
     * @param longName
     * @param routeType
     */
    public Route(String routeId, String shortName, String longName, short routeType) {
        this.routeId = routeId;
        this.shortName = shortName;
        this.longName = longName;
        this.routeType = routeType;
    }
    /**
     *
     */
    public String getRouteId() {return routeId;}
    /**
     *
     * @return
     */
    public String getShortName() {return shortName;}
    /**
     *
     * @return
     */
    public String getLongName() {return longName;}
    /**
     *
     * @return
     */
    public short getRouteType() {return routeType;}

}
