package it.sapienza.damose.realtimeposition;

import java.time.LocalDate;
import java.time.LocalTime;

import it.sapienza.damose.database.statistic.StatisticData;
import it.sapienza.damose.model.realtime.TripDelay;
/**
 * Classe rappresentante la predizione in base allo storico e/o al real time, fa una media pesata (80% ritardo ufficiale
 * e 20% media ritardo presa dal db) ritornando il possibile orario di arrivo
 */
public class Prediction {
	/**
	 *
	 * @param stopTime
	 * @param routeId
	 * @param delay
	 * @return LocalTime di arrivo in base alla predizione
	 */
    public LocalTime getPrediction(LocalTime stopTime, String routeId, TripDelay delay) {
        Integer rtDelay = delay != null ? delay.getDelay() : null;
        double delayPredict;
        int day = LocalDate.now().getDayOfWeek().getValue();
        int hour = LocalTime.now().getHour();
        double dbDelay = StatisticData.getAverageDelay(routeId, day, hour);
        double realtimeValue = rtDelay != null ? rtDelay.doubleValue() : 0.0;

        if (rtDelay == null) {
			delayPredict = dbDelay;
		} else {
			delayPredict = (realtimeValue * 0.8) + (dbDelay * 0.2);
		}

        long retLong = (long) delayPredict;
        return stopTime.plusSeconds(retLong);
    }
}
