package it.sapienza.damose.app;

import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
import it.sapienza.damose.ui.WelcomePageGuest;
/**
 * Classe di avvio dell'app
 */
public class Main {
	/**
	 *
	 * @param args
	 */
	public static void main(String[] args) {
        GTFSStaticFetcher.init();
        RealTimeScheduler r = new RealTimeScheduler();
        r.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WelcomePageGuest w = new WelcomePageGuest(GTFSStaticFetcher.getStops(), GTFSStaticFetcher.getRoutes());

    }
}