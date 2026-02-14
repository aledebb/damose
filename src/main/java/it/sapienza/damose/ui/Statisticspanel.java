package it.sapienza.damose.ui;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import it.sapienza.damose.database.statistic.StatisticData;

/**
 * Pannello per visualizzare le statistiche del servizio
 */
public class Statisticspanel extends JPanel {

    private double reliability;
    private double traffic;
    private int interruptions;
    private Map<String, Integer> punctualityStats;

    public Statisticspanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Carica i dati
        loadData();

        // Crea il contenuto
        createContent();
    }

    private void loadData() {
        // Carica le statistiche dal database
        reliability = StatisticData.getReliability();
        traffic = StatisticData.getTraffic();
        interruptions = StatisticData.getInterruptions();
        punctualityStats = StatisticData.getPunctualityStats();
    }

    private void createContent() {
        // Pannello principale con scroll
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titolo
        JLabel titleLabel = new JLabel("📊 Statistiche del Servizio");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(new Color(80, 30, 30));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(30));

        // Prima riga: Affidabilità e Traffico
        JPanel firstRow = new JPanel(new GridLayout(1, 2, 20, 0));
        firstRow.setOpaque(false);
        firstRow.setMaximumSize(new Dimension(800, 200));

        firstRow.add(createReliabilityCard());
        firstRow.add(createTrafficCard());

        mainPanel.add(firstRow);
        mainPanel.add(Box.createVerticalStrut(20));

        // Seconda riga: Puntualità e Interruzioni
        JPanel secondRow = new JPanel(new GridLayout(1, 2, 20, 0));
        secondRow.setOpaque(false);
        secondRow.setMaximumSize(new Dimension(800, 250));

        secondRow.add(createPunctualityCard());
        secondRow.add(createInterruptionsCard());

        mainPanel.add(secondRow);

        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Card per l'affidabilità generale
     */
    private JPanel createReliabilityCard() {
        JPanel card = new RoundedPanel(15, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titolo
        JLabel title = new JLabel("Affidabilità Generale");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(80, 30, 30));

        // Grafico circolare
        CircularGauge gauge = new CircularGauge(reliability, "%");
        gauge.setPreferredSize(new Dimension(150, 150));

        card.add(title, BorderLayout.NORTH);
        card.add(gauge, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card per il traffico medio
     */
    private JPanel createTrafficCard() {
        JPanel card = new RoundedPanel(15, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titolo
        JLabel title = new JLabel("Ritardo Medio (ultima ora)");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(80, 30, 30));

        // Valore
        JPanel valuePanel = new JPanel();
        valuePanel.setOpaque(false);
        valuePanel.setLayout(new BoxLayout(valuePanel, BoxLayout.Y_AXIS));

        int trafficMinutes = (int) Math.round(traffic / 60.0);
        JLabel valueLabel = new JLabel(trafficMinutes + " min");
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        valueLabel.setForeground(getColorForTraffic(trafficMinutes));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(getTrafficDescription(trafficMinutes));
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valuePanel.add(Box.createVerticalGlue());
        valuePanel.add(valueLabel);
        valuePanel.add(Box.createVerticalStrut(5));
        valuePanel.add(descLabel);
        valuePanel.add(Box.createVerticalGlue());

        card.add(title, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card per la puntualità
     */
    private JPanel createPunctualityCard() {
        JPanel card = new RoundedPanel(15, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titolo
        JLabel title = new JLabel("Distribuzione Puntualità");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(80, 30, 30));

        // Grafico a barre
        PunctualityChart chart = new PunctualityChart(punctualityStats);

        card.add(title, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card per le interruzioni
     */
    private JPanel createInterruptionsCard() {
        JPanel card = new RoundedPanel(15, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titolo
        JLabel title = new JLabel("Interruzioni del Servizio");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(80, 30, 30));

        // Contenuto
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        // Icona e valore
        JLabel iconLabel = new JLabel("⚠️");
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 60));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(interruptions + " corse");
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        valueLabel.setForeground(interruptions > 0 ? new Color(200, 50, 50) : new Color(50, 150, 50));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("cancellate o saltate oggi");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(valueLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(descLabel);
        contentPanel.add(Box.createVerticalGlue());

        card.add(title, BorderLayout.NORTH);
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private Color getColorForTraffic(int minutes) {
        if (minutes < 2)
		 {
			return new Color(50, 150, 50);  // Verde
		}
        if (minutes < 5)
		 {
			return new Color(255, 165, 0);  // Arancione
		}
        return new Color(200, 50, 50);  // Rosso
    }

    private String getTrafficDescription(int minutes) {
        if (minutes < 2) {
			return "Servizio regolare";
		}
        if (minutes < 5) {
			return "Ritardi moderati";
		}
        return "Forti ritardi";
    }

    /**
     * Componente gauge circolare per mostrare percentuali
     */
    class CircularGauge extends JPanel {
        private double value;
        private String unit;

        public CircularGauge(double value, String unit) {
            this.value = Math.max(0, Math.min(100, value));
            this.unit = unit;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 20;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // Sfondo grigio
            g2.setColor(new Color(230, 230, 230));
            g2.setStroke(new BasicStroke(15, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x, y, size, size, 0, 360);

            // Arco colorato in base al valore
            Color gaugeColor = getColorForValue(value);
            g2.setColor(gaugeColor);
            double angle = (value / 100.0) * 360.0;
            g2.drawArc(x, y, size, size, 90, -(int)angle);

            // Testo centrale
            String text = String.format("%.1f%s", value, unit);
            g2.setFont(new Font("SansSerif", Font.BOLD, 28));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getHeight();

            g2.setColor(new Color(80, 30, 30));
            g2.drawString(text, (getWidth() - textWidth) / 2, (getHeight() + textHeight / 2) / 2 - 5);

            g2.dispose();
        }

        private Color getColorForValue(double val) {
            if (val >= 90) {
				return new Color(50, 150, 50);
			}
            if (val >= 70) {
				return new Color(255, 165, 0);
			}
            return new Color(200, 50, 50);
        }
    }

    /**
     * Grafico a barre per la puntualità
     */
    class PunctualityChart extends JPanel {
        private Map<String, Integer> stats;

        public PunctualityChart(Map<String, Integer> stats) {
            this.stats = stats;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int onTime = stats.getOrDefault("ON_TIME", 0);
            int late = stats.getOrDefault("LATE", 0);
            int veryLate = stats.getOrDefault("VERY_LATE", 0);
            int total = onTime + late + veryLate;

            if (total == 0) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                g2.drawString("Nessun dato disponibile", 20, getHeight() / 2);
                g2.dispose();
                return;
            }

            int barHeight = 40;
            int spacing = 20;
            int startY = 30;
            int maxWidth = getWidth() - 150;

            // In orario
            drawBar(g2, "In orario (≤1 min)", onTime, total, startY, maxWidth, barHeight,
                    new Color(50, 150, 50));

            // Ritardo moderato
            drawBar(g2, "Ritardo (1-5 min)", late, total, startY + barHeight + spacing,
                    maxWidth, barHeight, new Color(255, 165, 0));

            // Forte ritardo
            drawBar(g2, "Forte ritardo (>5 min)", veryLate, total,
                    startY + (barHeight + spacing) * 2, maxWidth, barHeight, new Color(200, 50, 50));

            g2.dispose();
        }

        private void drawBar(Graphics2D g2, String label, int value, int total, int y,
                             int maxWidth, int height, Color color) {
            // Label
            g2.setColor(new Color(80, 30, 30));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(label, 10, y + 15);

            // Barra
            int barWidth = (int) ((value / (double) total) * maxWidth);

            // Sfondo
            g2.setColor(new Color(230, 230, 230));
            g2.fill(new RoundRectangle2D.Double(10, y + 20, maxWidth, height - 20, 10, 10));

            // Barra colorata
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(10, y + 20, barWidth, height - 20, 10, 10));

            // Valore
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String valueText = value + " (" + String.format("%.1f%%", (value / (double) total) * 100) + ")";
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(valueText);

            if (barWidth > textWidth + 10) {
                g2.drawString(valueText, 15 + barWidth - textWidth - 5, y + 35);
            } else {
                g2.setColor(new Color(80, 30, 30));
                g2.drawString(valueText, 15 + barWidth + 5, y + 35);
            }
        }
    }
}
