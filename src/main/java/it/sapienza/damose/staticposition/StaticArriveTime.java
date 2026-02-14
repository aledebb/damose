package it.sapienza.damose.staticposition;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import it.sapienza.damose.model.StopTime;
/**
 * classe per calcolo degli arrivi statici
 */
public class StaticArriveTime {

    public StaticArriveTime() {
    }
    /**
     *
     * @param stopId
     * @param now
     * @return
     */
    public static List<StopTime> calculateArrive(String stopId, LocalTime now) {
        return GTFSStaticFetcher.getStopTimes().stream()
        		.filter(st -> st.getStopId().equals(stopId))
        		.filter(st -> !st.getArrivalTime().isBefore(now))
        		.sorted(Comparator.comparing(StopTime::getArrivalTime))
        		.limit(4)
        		.collect(Collectors.toList());
    }
}