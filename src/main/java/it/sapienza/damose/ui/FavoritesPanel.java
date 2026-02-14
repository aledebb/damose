package it.sapienza.damose.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.ScrollPaneConstants;

import it.sapienza.damose.model.Stop;
import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.staticfetch.ArrivalInfo;

public class FavoritesPanel extends JPanel implements favoritesManager.FavoritesChangeListener {

    private JPanel listPanel;
    private ImageIcon starFilledIcon;
    private ImageIcon arrowDownIcon;
    private ImageIcon arrowUpIcon;

    public FavoritesPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(80, 30, 30));

        // Icone
        starFilledIcon = new ImageIcon(new ImageIcon("src/main/resources/icons/stellaPiena.png")
                .getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        arrowDownIcon = new ImageIcon(new ImageIcon("src/main/resources/icons/arrowDown.png")
                .getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        arrowUpIcon = new ImageIcon(new ImageIcon("src/main/resources/icons/arrowUp.png")
                .getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));

        // Pannello lista
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(80, 30, 30));

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        favoritesManager.addListener(this);

        refreshPanel(favoritesManager.getFavoriteStops());
    }

    private void refreshPanel(List<Stop> stops) {
        listPanel.removeAll();

        if (stops.isEmpty()) {
            JLabel emptyLabel = new JLabel("Nessuna fermata preferita");
            emptyLabel.setForeground(Color.WHITE);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            listPanel.add(Box.createVerticalStrut(10));
            listPanel.add(emptyLabel);
        }

        for (Stop stop : stops) {
            listPanel.add(createStopRow(stop));
            listPanel.add(Box.createVerticalStrut(5));
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createStopRow(Stop stop) {
        // WRAPPER PRINCIPALE - usa BorderLayout per garantire allineamento
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setBackground(new Color(172, 166, 166));
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        rowPanel.setPreferredSize(new Dimension(280, 40));

        // Riga principale: nome + icone
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(new Color(172, 166, 166));
        topRow.setPreferredSize(new Dimension(280, 40));
        topRow.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Label con nome e ID
        JLabel nameLabel = new JLabel("Nome: " + stop.getStopName() + " | ID: " + stop.getStopId());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setForeground(Color.BLACK);

        // Pannello icone a destra
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        iconPanel.setOpaque(false);

        JLabel starLabel = new JLabel(starFilledIcon);
        starLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        starLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                favoritesManager.remove(stop.getStopId());
            }
        });

        JLabel arrowLabel = new JLabel(arrowDownIcon);
        arrowLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        iconPanel.add(starLabel);
        iconPanel.add(arrowLabel);

        topRow.add(nameLabel, BorderLayout.CENTER);
        topRow.add(iconPanel, BorderLayout.EAST);

        // Info panel - USA BORDERLAYOUT per allineamento completo a sinistra
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(new Color(147, 60, 60));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        infoPanel.setVisible(false);

        // Contenitore per le labels - usa BoxLayout
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(147, 60, 60));
        contentPanel.setOpaque(false);

        // Separator
        JSeparator separator = new JSeparator();
        separator.setForeground(Color.LIGHT_GRAY);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        contentPanel.add(separator);
        contentPanel.add(Box.createVerticalStrut(5));

        // Ottieni gli arrivi
        List<ArrivalInfo> arrivals = RealTimeScheduler.isOnline()
                ? ArrivalInfo.getPredictedArrivals(stop.getStopId())
                : ArrivalInfo.getOfflineArrivals(stop.getStopId());

        if (arrivals.isEmpty()) {
            JLabel noArrivals = new JLabel("Nessun arrivo previsto");
            noArrivals.setForeground(Color.WHITE);
            noArrivals.setFont(new Font("SansSerif", Font.PLAIN, 12));
            noArrivals.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(noArrivals);
        } else {
            boolean isOnline = RealTimeScheduler.isOnline();
            int maxArrivals = Math.min(arrivals.size(), 4);

            for (int i = 0; i < maxArrivals; i++) {
                ArrivalInfo arrival = arrivals.get(i);

                String itemText = isOnline
                        ? String.format("%s - Ufficiale: %s | Predizione: %s",
                        arrival.getRouteId(),
                        arrival.getArrivalTime(),
                        arrival.getPrediction() != null
                                ? arrival.getPrediction()
                                : "n/d")
                        : String.format("%s - %s",
                        arrival.getRouteId(),
                        arrival.getArrivalTime());

                JLabel arrivalLabel = new JLabel(itemText);
                arrivalLabel.setForeground(Color.WHITE);
                arrivalLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
                arrivalLabel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                arrivalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                contentPanel.add(arrivalLabel);
            }
        }

        // Aggiungi contentPanel al BorderLayout WEST per allineamento a sinistra
        infoPanel.add(contentPanel, BorderLayout.WEST);

        // Toggle freccetta
        arrowLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                boolean isVisible = infoPanel.isVisible();

                // Toggle visibilità
                infoPanel.setVisible(!isVisible);

                // Cambia icona - IMPORTANTE: basati sul NUOVO stato
                if (!isVisible) {
                    // Il pannello ora è VISIBILE -> freccia SU
                    arrowLabel.setIcon(arrowUpIcon);

                    // Calcola altezza necessaria
                    int infoHeight = contentPanel.getPreferredSize().height + 20; // +20 per padding
                    if (infoHeight < 80) {
						infoHeight = 80;
					}

                    rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40 + infoHeight));
                    rowPanel.setPreferredSize(new Dimension(280, 40 + infoHeight));
                } else {
                    // Il pannello ora è NASCOSTO -> freccia GIÙ
                    arrowLabel.setIcon(arrowDownIcon);

                    rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                    rowPanel.setPreferredSize(new Dimension(280, 40));
                }

                // Forza repaint
                arrowLabel.repaint();
                rowPanel.revalidate();
                rowPanel.repaint();
                listPanel.revalidate();
                listPanel.repaint();
            }
        });

        // Assembla il rowPanel
        rowPanel.add(topRow, BorderLayout.NORTH);
        rowPanel.add(infoPanel, BorderLayout.CENTER);

        return rowPanel;
    }

    @Override
    public void onFavoritesChanged(List<Stop> favorites) {
        refreshPanel(favorites);
    }
}