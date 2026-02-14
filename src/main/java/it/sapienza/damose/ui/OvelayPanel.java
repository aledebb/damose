package it.sapienza.damose.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Area;

import javax.swing.JPanel;

public class OvelayPanel extends JPanel
{
    private Shape hole;

    public OvelayPanel(Shape hole)
    {
        this.hole=hole;
        setOpaque(false);
    }
    @Override
	protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0,0,0,100));

        Area area = new Area(new Rectangle(0,0,getWidth(),getHeight()));

        area.subtract(new Area(hole));

        g2.fill(area);

        g2.dispose();

    }

    @Override
	public boolean contains(int x, int y)
    {
        return !hole.contains(x, y);
    }

    public void setHole(Shape hole)
    {
        this.hole = hole;
        repaint();
    }
}
