package it.sapienza.damose.mapview.waypoint;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalTime;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;

import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * Classe ButtonContainer per veicoli statici
 */
public class StaticVehicleContainer extends DefaultWaypoint implements ButtonContainer {
	private String route;
	private JButton btn;
	private short type;
	private String headsign;
	private String stop;
	private LocalTime time;

	/**
	 * Costruttore
	 */
	public StaticVehicleContainer(String route, GeoPosition coord, short type, String headsign, String stop, LocalTime time) {
		super(coord);
		this.route = route;
		this.type = type;
		this.headsign = headsign;
		this.stop = stop;
		this.time = time;
		initButton();
	}

	@Override
	public JButton getBtn() { return btn; }

	public void setBtn(JButton btn) { this.btn = btn; }

	@Override
	public void initButton() {
		String path;

		switch (type) {
			case 3:
				path = "/icons/bus.png";
				break;
			case 0:
				path = "/icons/tram.png";
				break;
			case 1:
				path = "/icons/train.png";
				break;
			case 2:
				path = "/icons/train.png";
				break;
			default:
				path = "/icons/bus.png";
		}

		btn = new ClickableVehicle(path);
		btn.addActionListener(e -> showModernPopup());
	}

	private void showModernPopup() {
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

		// Icona veicolo
		String vehicleEmoji = getVehicleEmoji(type);

		JLabel titleLabel = new JLabel(vehicleEmoji + " Linea " + route);
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
		titleLabel.setForeground(new Color(60, 20, 20));

		JLabel typeLabel = new JLabel(getVehicleTypeName(type));
		typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
		typeLabel.setForeground(Color.GRAY);

		JPanel textPanel = new JPanel();
		textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
		textPanel.setOpaque(false);
		textPanel.add(titleLabel);
		textPanel.add(Box.createVerticalStrut(3));
		textPanel.add(typeLabel);

		headerPanel.add(textPanel, BorderLayout.CENTER);

		// ========== SEPARATORE ==========
		JSeparator separator = new JSeparator();
		separator.setForeground(new Color(200, 200, 200));

		// ========== CONTENT ==========
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

		// Direzione
		JPanel directionPanel = createInfoRow("🎯 Direzione:", headsign, 0);
		contentPanel.add(directionPanel);
		contentPanel.add(Box.createVerticalStrut(6));

		// Prossima fermata
		JPanel stopPanel = createInfoRow("📍 Prossima fermata:", stop, 1);
		contentPanel.add(stopPanel);
		contentPanel.add(Box.createVerticalStrut(6));

		// Orario di arrivo
		JPanel timePanel = createInfoRow("🕐 Arrivo previsto:", time.toString(), 2);
		contentPanel.add(timePanel);

		// ========== ASSEMBLA ==========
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

	private JPanel createInfoRow(String label, String value, int index) {
		JPanel panel = new JPanel(new BorderLayout(10, 0));
		panel.setBackground(index % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));

		JLabel labelComponent = new JLabel(label);
		labelComponent.setFont(new Font("SansSerif", Font.BOLD, 12));
		labelComponent.setForeground(new Color(80, 30, 30));

		JLabel valueComponent = new JLabel(value);
		valueComponent.setFont(new Font("SansSerif", Font.PLAIN, 12));
		valueComponent.setForeground(Color.DARK_GRAY);

		panel.add(labelComponent, BorderLayout.WEST);
		panel.add(valueComponent, BorderLayout.EAST);

		return panel;
	}

	private String getVehicleEmoji(int type) {
		switch (type) {
			case 0: return "🚃"; // Tram
			case 1: return "🚆"; // Metro
			case 2: return "🚂"; // Treno
			case 3: return "🚌"; // Bus
			default: return "🚐";
		}
	}

	private String getVehicleTypeName(int type) {
		switch (type) {
			case 0: return "Tram";
			case 1: return "Metropolitana";
			case 2: return "Treno";
			case 3: return "Autobus";
			default: return "Veicolo";
		}
	}
}