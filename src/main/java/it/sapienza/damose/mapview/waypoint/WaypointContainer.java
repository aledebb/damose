package it.sapienza.damose.mapview.waypoint;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;

import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.staticfetch.ArrivalInfo;
import it.sapienza.damose.ui.favoritesManager;

public class WaypointContainer extends DefaultWaypoint implements ButtonContainer {
    private String name;
    private String id;
    private JButton btn;
    private static boolean isGuestMode = false;

    // Icone
    private static ImageIcon starEmptyIcon;
    private static ImageIcon starFilledIcon;

    static {
        try {
            starEmptyIcon = new ImageIcon(new ImageIcon("src/main/resources/icons/stellinagpt.png")
                    .getImage().getScaledInstance(18, 18, java.awt.Image.SCALE_SMOOTH));
            starFilledIcon = new ImageIcon(new ImageIcon("src/main/resources/icons/stellaPiena.png")
                    .getImage().getScaledInstance(18, 18, java.awt.Image.SCALE_SMOOTH));
        } catch (Exception e) {
            System.err.println("Errore caricamento icone stellina: " + e.getMessage());
            starEmptyIcon = new ImageIcon();
            starFilledIcon = new ImageIcon();
        }
    }

    public WaypointContainer(String name, String id, GeoPosition coord) {
        super(coord);
        this.name = name;
        this.id = id;
        initButton();
    }

    @Override
    public JButton getBtn() { return btn; }

    public void setBtn(JButton btn) { this.btn = btn; }

    public static void setGuestMode(boolean guestMode) { isGuestMode = guestMode; }

    @Override
    public void initButton() {
    	btn = new ClickableWaypoint();
        btn.addActionListener(e -> showPopupMenu());
    }

    private void showPopupMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setLayout(new BorderLayout());
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(108, 40, 40), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // ========== HEADER ==========
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 240, 235));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel nameLabel = new JLabel("📍 " + name);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setForeground(new Color(60, 20, 20));

        JLabel idLabel = new JLabel("ID: " + id);
        idLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        idLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(idLabel);

        // Stellina
        boolean isFavorite = favoritesManager.isFavorite(id);
        JLabel starLabel = new JLabel(isFavorite ? starFilledIcon : starEmptyIcon);
        starLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        starLabel.setToolTipText(isFavorite ? "Rimuovi dai preferiti" : "Aggiungi ai preferiti");

        // ✅ FIX: Gestione veloce e diretta (come prima, senza thread)
        starLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isGuestMode) {
                    JOptionPane.showMessageDialog(null, "Accedi per aggiungere preferiti",
                            "Login richiesto", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // ✅ Esegui direttamente - veloce come prima
                boolean wasFav = favoritesManager.isFavorite(id);
                if (wasFav) {
                    favoritesManager.remove(id);
                    starLabel.setIcon(starEmptyIcon);
                    starLabel.setToolTipText("Aggiungi ai preferiti");
                } else {
                    favoritesManager.add(id, name);
                    starLabel.setIcon(starFilledIcon);
                    starLabel.setToolTipText("Rimuovi dai preferiti");
                }
            }
        });

        headerPanel.add(textPanel, BorderLayout.CENTER);
        headerPanel.add(starLabel, BorderLayout.EAST);

        // ========== SEPARATORE ==========
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(200, 200, 200));

        // ========== CONTENT ==========
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        List<ArrivalInfo> arrivals = RealTimeScheduler.isOnline()
                ? ArrivalInfo.getPredictedArrivals(id)
                : ArrivalInfo.getOfflineArrivals(id);

        if (arrivals.isEmpty()) {
            JLabel noArrivals = new JLabel("⏱️ Nessun arrivo previsto");
            noArrivals.setFont(new Font("SansSerif", Font.ITALIC, 12));
            noArrivals.setForeground(Color.GRAY);
            contentPanel.add(noArrivals);
        } else {
            JLabel arrivalsTitle = new JLabel("🚌 Prossimi Arrivi:");
            arrivalsTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
            arrivalsTitle.setForeground(new Color(80, 30, 30));
            contentPanel.add(arrivalsTitle);
            contentPanel.add(Box.createVerticalStrut(8));

            boolean isOnline = RealTimeScheduler.isOnline();
            int maxArrivals = Math.min(arrivals.size(), 4);

            for (int i = 0; i < maxArrivals; i++) {
                ArrivalInfo arrival = arrivals.get(i);

                JPanel arrivalPanel = new JPanel(new BorderLayout(10, 0));
                arrivalPanel.setBackground(i % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                arrivalPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));

                JLabel routeLabel = new JLabel("🚍 " + arrival.getRouteId());
                routeLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
                routeLabel.setForeground(new Color(147, 60, 60));

                JPanel timePanel = new JPanel();
                timePanel.setLayout(new BoxLayout(timePanel, BoxLayout.Y_AXIS));
                timePanel.setOpaque(false);

                if (isOnline) {
                    JLabel officialLabel = new JLabel("📅 Ufficiale: " + arrival.getArrivalTime());
                    officialLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    officialLabel.setForeground(Color.DARK_GRAY);
                    officialLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

                    String predText = arrival.getPrediction() != null
                            ? "⏰ Predizione: " + arrival.getPrediction()
                            : "⏰ Predizione: n/d";
                    JLabel predLabel = new JLabel(predText);
                    predLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
                    predLabel.setForeground(new Color(0, 120, 0));
                    predLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

                    timePanel.add(officialLabel);
                    timePanel.add(Box.createVerticalStrut(2));
                    timePanel.add(predLabel);
                } else {
                    JLabel timeLabel = new JLabel("🕐 " + arrival.getArrivalTime());
                    timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                    timeLabel.setForeground(Color.DARK_GRAY);
                    timePanel.add(timeLabel);
                }

                arrivalPanel.add(routeLabel, BorderLayout.WEST);
                arrivalPanel.add(timePanel, BorderLayout.EAST);

                contentPanel.add(arrivalPanel);
                if (i < maxArrivals - 1) {
                    contentPanel.add(Box.createVerticalStrut(6));
                }
            }
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(separator, BorderLayout.NORTH);
        centerPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        menu.add(mainPanel);
        menu.show(btn, btn.getWidth() / 2, btn.getHeight() / 2);
    }
}