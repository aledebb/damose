package it.sapienza.damose.mapview.waypoint;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Point2D;

import javax.swing.JButton;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointPainter;

public class IconPrinter extends WaypointPainter<ButtonContainer> {
	/**
	 * inserisce componente grafica nella mappa
	 */
	@Override
	protected void doPaint(Graphics2D g, JXMapViewer map, int width, int height) {
		for(ButtonContainer wp: getWaypoints()) {
			Point2D point = map.getTileFactory().geoToPixel(wp.getPosition(), map.getZoom());
			Rectangle rect = map.getViewportBounds();
			int x = (int) (point.getX()-rect.getX());
			int y = (int) (point.getY()-rect.getY());
			JButton btn = wp.getBtn();
			int btnSet1 = x-btn.getWidth()/2;
			int btnSet2 = y-btn.getHeight()/2;
			btn.setLocation(btnSet1, btnSet2);
		}
	}
}
