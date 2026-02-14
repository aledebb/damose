package it.sapienza.damose.mapview;

import java.awt.BorderLayout;
import java.io.File;

import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.cache.FileBasedLocalCache;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
/**
 *  Classe mappa realtime
 */
public class RealTimeMap extends JPanel {

	private static final long serialVersionUID = 3492159629307064358L;
	private final JXMapViewer mapViewer;

	public RealTimeMap() {
		mapViewer = new JXMapViewer();
		//zoom minimo limitato a 8 (tutto il territorio coperto dai mezzi)
		 TileFactoryInfo info = new TileFactoryInfo(1, 8, 19, 256, true, true,"https://tile.openstreetmap.org",
	                "x", "y", "z") {
	            @Override
	            public String getTileUrl(int x, int y, int zoom) {
	                int z = 19 - zoom;
	                return String.format("https://tile.openstreetmap.org/%d/%d/%d.png", z, x, y);
	            }
	        };
		DefaultTileFactory tileFact = new DefaultTileFactory(info);
		File dir = new File("tilecache");
		FileBasedLocalCache cache = new FileBasedLocalCache(dir, false);
		tileFact.setLocalCache(cache);
	    tileFact.setThreadPoolSize(8);
        GeoPosition rome = new GeoPosition(41.9028, 12.4964);
        mapViewer.setTileFactory(tileFact);
        mapViewer.setAddressLocation(rome);
		MouseInputListener mouse = new PanMouseInputListener(mapViewer);
		ZoomMouseWheelListenerCursor wheel = new ZoomMouseWheelListenerCursor(mapViewer);
		mapViewer.addMouseListener(mouse);
		mapViewer.addMouseMotionListener(mouse);
		mapViewer.addMouseWheelListener(wheel);
		setLayout(new BorderLayout());
		add(mapViewer, BorderLayout.CENTER);
	}
	/**
	 * Metodo utilità
	 * @param position
	 */
	public void setPosition(GeoPosition position) {
	    mapViewer.setAddressLocation(position);
	}

	/**
	 *
	 * @return restituisce istanza mappa
	 */
	public JXMapViewer getMap() {
		return mapViewer;
	}


}
