package it.sapienza.damose.mapview.waypoint;

import java.awt.Cursor;
import java.awt.Dimension;

import javax.swing.ImageIcon;
import javax.swing.JButton;
/**
 * Classe per rappresentare l'area cliccabile del veicolo
 */
public class ClickableVehicle extends JButton {

    private static final long serialVersionUID = 4853864172076465282L;
    /**
     * Classe rappresentante l'icona del veicolo schiacciabile
     * @param iconPath path dell'icona
     */
    public ClickableVehicle(String iconPath) {
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setOpaque(false);
        this.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.setSize(new Dimension(16, 24));
        this.setIcon(new ImageIcon(getClass().getResource(iconPath)));
    }
}
