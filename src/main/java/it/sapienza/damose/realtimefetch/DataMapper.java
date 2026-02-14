package it.sapienza.damose.realtimefetch;

import com.google.transit.realtime.GtfsRealtime.VehiclePosition;

/**
 * Interfaccia funzionale con lo scopo di mappare dati realtime e statici
 * @param <T>
 */
@FunctionalInterface
public interface DataMapper<T> {
	/**
	 *
	 * @param v
	 * @return valore preso da dati statici
	 */
    T find(VehiclePosition v);
}