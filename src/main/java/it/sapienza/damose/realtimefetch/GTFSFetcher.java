	package it.sapienza.damose.realtimefetch;

	import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.transit.realtime.GtfsRealtime;
import com.google.transit.realtime.GtfsRealtime.Position;
import com.google.transit.realtime.GtfsRealtime.TripUpdate;
import com.google.transit.realtime.GtfsRealtime.TripUpdate.StopTimeUpdate;
import com.google.transit.realtime.GtfsRealtime.VehiclePosition;
import com.google.transit.realtime.GtfsRealtime.VehiclePosition.OccupancyStatus;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
	/**
	 * Classe rappresentante il fetcher real time. Metodi fetch chiamati ogni 30 secondi o 5 minuti
	 */
	public class GTFSFetcher {

	    private static final String VEHICLE_POSITIONS_URL =
	            "https://romamobilita.it/wp-content/uploads/drupal/rome_rtgtfs_vehicle_positions_feed.pb";

	    private static final String TRIP_UPDATES_URL =
	            "https://romamobilita.it/wp-content/uploads/drupal/rome_rtgtfs_trip_updates_feed.pb";

	    /**
	     * trova headsign corrispondente dai dati statici
	     */
	    private static final DataMapper<String> findHeadSign = (v) -> {
	        if (v.getTrip() == null || v.getTrip().getTripId() == null) {
				return "Capolinea non disponibile";
			}
	        String id = v.getTrip().getTripId();
	        Trip t = GTFSStaticFetcher.getTripsMap().get(id);
	        return t != null && t.getHeadsign() != null && !t.getHeadsign().isEmpty()? t.getHeadsign(): "Capolinea non trovato";
	    };

	    /**
	     * trova il tipo di mezzo dai dati statici
	     */
	    private static final DataMapper<Short> findType = (v) -> {
	        String id = v.getTrip().getRouteId();
	        Route r = GTFSStaticFetcher.getRoutesMap().get(id);
	        return r != null ? r.getRouteType() : 3;
	    };
	    /**
	     *
	     * @return fetch della posizione veicoli + altre informazioni
	     */
	    public static List<VehicleInfo> fetchVehiclePositions() {
	        List<VehicleInfo> vehicles = Collections.synchronizedList(new ArrayList<>());

	        try (InputStream is = new URL(VEHICLE_POSITIONS_URL).openStream()) {

	            GtfsRealtime.FeedMessage feed =
	                    GtfsRealtime.FeedMessage.parseFrom(is);

	            feed.getEntityList().parallelStream()
	                .filter(GtfsRealtime.FeedEntity::hasVehicle)
	                .forEach(entity -> {

	                    VehiclePosition v = entity.getVehicle();
	                    String stopId = "";
	                    if (v.hasStopId()) {
	                    	stopId = v.getStopId();
	                    }
	                    if (v.hasPosition()) {
	                        Position p = v.getPosition();
	                        if (p.hasLatitude() && p.hasLongitude()) {
	                        }
	                    }

	                    SeatsStatus seats =v.hasOccupancyStatus()? setOccupancy(v.getOccupancyStatus())	 : SeatsStatus.NO_DATA_AVAILABLE;

	                    short type = findType.find(v).shortValue();

	                    String headSign = findHeadSign.find(v);

	                    vehicles.add(new VehicleInfo(v.getVehicle().getId(),v.getTrip().getRouteId(),v.getTrip().getTripId(),v.getPosition().getLongitude(),
	                        v.getPosition().getLatitude(),v.getTimestamp(),v.getTrip().getDirectionId(), stopId != "" ? stopId : "Non trovata",headSign,
	                        type,seats ));
	                });
	        } catch (InvalidProtocolBufferException e) {
	        	System.err.println("Errore dati inviati da atac");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        return vehicles;
	    }
	    /**
	     *
	     * @return fetch degli updates dei trips
	     */
	    public static List<TripDelay> fetchTripUpdates() {
	        List<TripDelay> delays = Collections.synchronizedList(new ArrayList<>());

	        LocalDateTime now = LocalDateTime.now();
	        int hour = now.getHour();
	        int day = now.getDayOfWeek().getValue();

	        try (InputStream is = new URL(TRIP_UPDATES_URL).openStream()) {

	            GtfsRealtime.FeedMessage feed = GtfsRealtime.FeedMessage.parseFrom(is);

	            feed.getEntityList().parallelStream()
	                .filter(GtfsRealtime.FeedEntity::hasTripUpdate)
	                .forEach(entity -> {

	                	if (entity == null) {
	                		return;
	                	}

	                    TripUpdate tu = entity.getTripUpdate();
	                    String routeId = tu.getTrip().getRouteId();
	                    String tripId = tu.getTrip().getTripId();

	                    TripStatusCodes tripStatus = TripStatusCodes.SCHEDULED;
	                    if (tu.getTrip().hasScheduleRelationship()) {
	                        tripStatus = switch (tu.getTrip().getScheduleRelationship()) {
	                            case CANCELED -> TripStatusCodes.CANCELED;
	                            case ADDED -> TripStatusCodes.ADDED;
	                            case UNSCHEDULED -> TripStatusCodes.UNSCHEDULED;
	                            default -> TripStatusCodes.SCHEDULED;
	                        };
	                    }

	                    if (tripStatus == TripStatusCodes.CANCELED) {
	                        delays.add(new TripDelay(routeId, tripId, "Cancellata", 0, hour, day,
	                                TripStatusCodes.CANCELED, TripStatusCodes.NO_DATA, 0));
	                        return;
	                    }

	                    for (StopTimeUpdate stu : tu.getStopTimeUpdateList()) {
	                        if (stu == null) {
								continue;
							}

	                        TripStatusCodes stopStatus = TripStatusCodes.SCHEDULED;
	                        if (stu.hasScheduleRelationship()) {
	                            stopStatus = switch (stu.getScheduleRelationship()) {
	                            	case SCHEDULED -> TripStatusCodes.SCHEDULED;
	                                case NO_DATA -> TripStatusCodes.NO_DATA;
	                                case SKIPPED -> TripStatusCodes.SKIPPED;
	                                case UNSCHEDULED -> TripStatusCodes.UNSCHEDULED;
	                                default -> TripStatusCodes.NO_DATA;
	                            };
	                        }

	                        int delay = 0;
	                        long time = 0;

	                        if (stu.hasArrival() && stu.getArrival().hasDelay()) {
	                            delay = stu.getArrival().getDelay();
	                            time = stu.getArrival().getTime();

	                        }

	                        delays.add(new TripDelay(routeId, tripId, stu.getStopId(), delay, hour, day, tripStatus, stopStatus, time));
	                    }

	                });

	        } catch (InvalidProtocolBufferException e) {
	        	System.err.println("Errore dati inviati da atac");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	        return delays;
	    }

	    /**
	     * seleziona lo stato occupazione corrispondente
	     */
	    private static SeatsStatus setOccupancy(OccupancyStatus s) {
	        switch (s) {
	        	case EMPTY: return SeatsStatus.EMPTY;
	        	case MANY_SEATS_AVAILABLE: return SeatsStatus.MANY_SEATS_AVAILABLE;
	        	case FEW_SEATS_AVAILABLE: return SeatsStatus.FEW_SEATS_AVAILABLE;
	        	case STANDING_ROOM_ONLY: return SeatsStatus.STANDING_ROOM_ONLY;
	        	case CRUSHED_STANDING_ROOM_ONLY: return SeatsStatus.CRUSHED_STANDING_ROOM_ONLY;
	        	case FULL: return SeatsStatus.FULL;
	        	case NOT_ACCEPTING_PASSENGERS: return SeatsStatus.NOT_ACCEPTING_PASSENGERS;
	        	case NOT_BOARDABLE: return SeatsStatus.NOT_BOARDABLE;
	        	default: return SeatsStatus.NO_DATA_AVAILABLE;
	        }
	    }
	}