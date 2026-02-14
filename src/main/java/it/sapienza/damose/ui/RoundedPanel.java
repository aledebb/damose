package it.sapienza.damose.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class RoundedPanel extends JPanel
{
    private int cornerRadius=20;
    private Color bgcolor = new Color(172, 166, 166);

    public RoundedPanel(int cornerRadius)
    {
        super();
        this.cornerRadius = cornerRadius;
        this.setOpaque(false);
    }

    public RoundedPanel(int cornerRadius, Color bgcolor)
    {
        super();
        this.cornerRadius = cornerRadius;
        this.bgcolor = bgcolor;
        this.setOpaque(false);
    }

    public void setBackgroundColor(Color bgcolor)
    {
        this.bgcolor = bgcolor;
        repaint();
    }
    @Override
	protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(bgcolor);
        g2.fillRoundRect(0,0,getWidth(),getHeight(),cornerRadius,cornerRadius);
        g2.dispose();
    }

}
