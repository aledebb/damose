package it.sapienza.damose.realtimefetch;
/**
 * Enum di utilità per stati di trip/stop di GTFS
 */
public enum TripStatusCodes {
    SCHEDULED,
    ADDED,
    CANCELED,
    SKIPPED,
    UNSCHEDULED,
    DUPLICATED,
    NO_DATA
}