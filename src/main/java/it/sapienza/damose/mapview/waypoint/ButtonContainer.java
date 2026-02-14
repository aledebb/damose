package it.sapienza.damose.mapview.waypoint;

import javax.swing.JButton;

import org.jxmapviewer.viewer.Waypoint;
/**
 * interfaccia di utilità per rappresentare tutte le classi waypoints create da noi
 */
public interface ButtonContainer extends Waypoint {
	/**
	 * metodo per inizializzare bottone
	 */
	public void initButton();
	/**
	 *
	 * @return ritorna il bottone
	 */
	public JButton getBtn();

}
