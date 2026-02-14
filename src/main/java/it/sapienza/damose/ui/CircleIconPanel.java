package it.sapienza.damose.ui;


import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;

import javax.swing.JPanel;

public class CircleIconPanel extends JPanel
{
    private Image image;

    public CircleIconPanel(Image image) {
        this.image = image;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Maschera circolare
            Shape circle = new Ellipse2D.Double(0, 0, getWidth(), getHeight());
            g2.setClip(circle);

            // Disegna l'immagine adattandola al cerchio
            g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);

            // Opzionale: bordo bianco
            g2.setClip(null);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.draw(circle);

            g2.dispose();
        }
    }
    public void setImage(Image img) {
        this.image = img;
        repaint(); // ridisegna subito il pannello
    }
}