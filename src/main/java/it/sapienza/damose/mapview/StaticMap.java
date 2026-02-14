package it.sapienza.damose.mapview;

import java.awt.BorderLayout;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.net.URL;

import javax.swing.JPanel;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;

/**
 * mappa statica con limiti non oltrepassabili
 */
public class StaticMap extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int MIN_ZOOM = 1;
    private static final int MAX_ZOOM = 7;
    private static final int DEFAULT_ZOOM = 4;
    private static final GeoPosition ROME =new GeoPosition(41.9028, 12.4964);
    private static final double MIN_LAT = 41.655;
    private static final double MAX_LAT = 42.050;
    private static final double MIN_LON = 12.235;
    private static final double MAX_LON = 12.855;

    private final JXMapViewer mapViewer;
    private boolean fixing = false;

    public StaticMap() {
        mapViewer = new JXMapViewer();

        TileFactoryInfo info = new OSMTileFactoryInfo("Offline", "") {
            @Override
            public String getTileUrl(int x, int y, int zoom) {
                int osmZoom = 19 - zoom;
                String path = "statictiles/" + osmZoom + "/" + x + "/" + y + ".png";
                URL res = getClass().getClassLoader().getResource(path);
                System.out.println(res);
                return res != null ? res.toString() : "file/nonpresente.png";
            }
        };



        DefaultTileFactory factory = new DefaultTileFactory(info);
        factory.setThreadPoolSize(8);


        mapViewer.setTileFactory(factory);
        mapViewer.setAddressLocation(ROME);
        mapViewer.setZoom(DEFAULT_ZOOM);

        mapViewer.addPropertyChangeListener("center", evt -> forceMapBounds());
        mapViewer.addPropertyChangeListener("zoom", evt -> forceMapBounds());

        BoundedPanMouseInputListener pan =new BoundedPanMouseInputListener(mapViewer);

        mapViewer.addMouseListener(pan);
        mapViewer.addMouseMotionListener(pan);

        mapViewer.addMouseWheelListener(e -> {
            int z = mapViewer.getZoom() + e.getWheelRotation();
            z = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, z));
            mapViewer.setZoom(z);
        });

        setLayout(new BorderLayout());
        add(mapViewer, BorderLayout.CENTER);
    }
    /**
     * forza i limiti della mappa, impedendo di andare oltre
     */
    private void forceMapBounds() {
        if (fixing) {
			return;
		}
        fixing = true;

        try {
            Rectangle v = mapViewer.getViewportBounds();
            int z = mapViewer.getZoom();

            if (v.width == 0 || v.height == 0) {
				return;
			}

            Point2D min = mapViewer.getTileFactory().geoToPixel(
                    new GeoPosition(MIN_LAT, MIN_LON), z);

            Point2D max = mapViewer.getTileFactory().geoToPixel(
                    new GeoPosition(MAX_LAT, MAX_LON), z);

            double x = v.x;
            double y = v.y;
            boolean changed = false;

            if (x < min.getX()) {
                x = min.getX();
                changed = true;
            }

            if (x + v.width > max.getX()) {
                x = max.getX() - v.width;
                changed = true;
            }

            if (y < max.getY()) {
                y = max.getY();
                changed = true;
            }

            if (y + v.height > min.getY()) {
                y = min.getY() - v.height;
                changed = true;
            }

            if (changed) {
                GeoPosition center = mapViewer.getTileFactory().pixelToGeo(
                        new Point2D.Double(
                                x + v.width / 2.0,
                                y + v.height / 2.0
                        ),
                        z
                );
                mapViewer.setCenterPosition(center);
            }

        } finally {
            fixing = false;
        }
    }
    /**
     *
     * @return istanza della mappa
     */
    public JXMapViewer getMap() {
        return mapViewer;
    }
    /**
     * Metodo utilità per settare posizione
     * @param p
     */
    public void setPosition(GeoPosition p) {
        mapViewer.setAddressLocation(p);
    }

    /**
     * Inner class privata rappresentante il listener che andrà a controllare ad ogni movimento del mouse se si superano i limiti
     */
    private class BoundedPanMouseInputListener extends PanMouseInputListener {

        public BoundedPanMouseInputListener(JXMapViewer v) {
            super(v);
        }
        /**
         * controlla quando si trascina
         */
        @Override
        public void mouseDragged(MouseEvent e) {
            super.mouseDragged(e);
            forceMapBounds();
        }
        /**
         * controlla quando si rilascia
         */
        @Override
        public void mouseReleased(MouseEvent e) {
            super.mouseReleased(e);
            forceMapBounds();
        }
    }
}