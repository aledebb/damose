package it.sapienza.damose.mapview.waypoint;

import java.awt.Cursor;
import java.awt.Dimension;

import javax.swing.ImageIcon;
import javax.swing.JButton;
/**
 * Classe per rappresentare l'area cliccabile del waypoint
 */
public class ClickableWaypoint extends JButton {
	private static final long serialVersionUID = 4439502385886505670L;
	/**
	 * Classe rappresentante l'icona del waypoint schiacciabile
	 */
	public ClickableWaypoint() {
	    this.setContentAreaFilled(false);
	    this.setBorderPainted(false);
	    this.setFocusPainted(false);
	    this.setOpaque(false);
	    this.setCursor(new Cursor(Cursor.HAND_CURSOR));
	    this.setSize(new Dimension(32, 32));
	    var url = getClass().getResource("/icons/pin.png");
	    this.setIcon(new ImageIcon(url));
	    }
	}


